package hms.spm.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.core.service.CampaignService;
import hms.spm.core.service.UserService;
import hms.spm.core.service.UssdPromoException;
import hms.spm.core.service.UssdPromoService;
import hms.spm.orm.dto.*;
import hms.spm.orm.model.*;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.Serializable;
import java.util.*;

/**
 * (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @author Yasitha Thilakaratne
 * @since 04/6/16 4:00 PM
 */
@Controller
@RequestMapping("ussd-promos")
public class UssdPromoController extends BaseController {

    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(UssdPromoController.class);

    @Autowired
    private UssdPromoService ussdPromoService;

    @Autowired
    private UserService userService;

    @Autowired
    private CampaignService campaignService;

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String viewPromos(ModelMap modelMap) {

        try {
            User currentUser = getCurrentUser();

            logger.debug("{} is redirected to ussd promo page", currentUser.getName());

            modelMap.put("admin", isAdmin());
            modelMap.put("currentUser", currentUser);
            return "ussdPromo/promoManager";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/500";
        }
    }

    @RequestMapping(value = "/all-promos", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getAllPromosJsonData(@RequestParam("limit") int limit,
                                       @RequestParam("offset") int offset,
                                       @RequestParam(required = false, value = "search") String searchKey) {

        try {
            logger.debug("{} requested for all promos", getCurrentUserName());

            List<UssdPromo> ussdPromos;
            long rowCount;
            if (isAdmin()) {
                ussdPromos = ussdPromoService.getAllActiveUssdPromosByName(searchKey, offset, limit, null, null, true);
                rowCount = ussdPromoService.getAllActiveUssdPromoCountByName(searchKey, true);
            } else {
                User currentUser = getCurrentUser();
                ussdPromos = ussdPromoService
                        .getAllActiveUssdPromosByNameAndUser(searchKey, currentUser, offset, limit, null, null, true);
                rowCount = ussdPromoService.getAllActiveUssdPromoCountByNameAndUser(searchKey, currentUser, true);
            }

            List<UssdPromoDto> ussdPromoDtos = new ArrayList<>();

            for (UssdPromo ussdPromo : ussdPromos) {
                ussdPromoDtos.add(new UssdPromoDto(ussdPromo.getId(), ussdPromo.getName(), ussdPromo.getCreatedDate(),
                        ussdPromo.getUser().getName(), ussdPromo.getUssdServiceCode(), ussdPromo.getStatus()));
            }

            return new ObjectListWrapperDto(rowCount, ussdPromoDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/create", method = RequestMethod.GET)
    public String createPromo(ModelMap modelMap) {

        try {
            User currentUser = getCurrentUser();

            logger.debug("{} requested create promo page", currentUser.getName());

            UssdPromo currentPromo = new UssdPromo();
            modelMap.put("currentPromo", currentPromo);
            modelMap.put("currentUser", currentUser);
            modelMap.put("operation", "Create");

            if (isAdmin(currentUser)) {
                List<User> users = userService.getAllNonAdminUsers();
                modelMap.put("users", users);
            } else {
                List<Campaign> campaigns = campaignService.getActiveCampaignsByUserAndCampaignType(CampaignType.VOTE,
                        currentUser, true);
                modelMap.put("campaigns", campaigns);
            }

            return "ussdPromo/createPromo";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/500";
        }
    }

    @RequestMapping(value = "/edit/{id}", method = RequestMethod.GET)
    public String editPromo(ModelMap modelMap, @PathVariable("id") long id) {

        try {
            User currentUser = getCurrentUser();

            logger.debug("{} requested edit promo page", currentUser.getName());

            UssdPromo currentPromo = ussdPromoService.getUssdPromoById(id);
            if (UssdPromo.DELETED.equals(currentPromo.getStatus())) {
                return "redirect:/403";
            }

            modelMap.put("currentPromo", currentPromo);
            modelMap.put("currentUser", currentUser);
            modelMap.put("operation", "Edit");

            List<Campaign> campaigns = campaignService.getActiveCampaignsByUserAndCampaignType(CampaignType.VOTE,
                    currentPromo.getUser(), true);
            modelMap.put("campaigns", campaigns);
            modelMap.put("selectedCamps", currentPromo.getUssdCampaigns());

            return "ussdPromo/createPromo";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/500";
        }
    }

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public String createPromo(@ModelAttribute UssdPromo ussdPromo,
                              @RequestParam("campaign-select") List<Long> campaignList, @RequestParam
    Map<String, String> request, RedirectAttributes redirectAttributes) {

        try {
            List<Campaign> campaigns = campaignService.getCampaignListByIdList(campaignList);

            HashMap<Integer, Campaign> campaignHashMap = new HashMap<>();
            for (Campaign campaign : campaigns) {
                try {
                    int shortCut = Integer.parseInt(request.get("campaign-" + campaign.getId() + "-short-cut"));
                    campaignHashMap.put(shortCut, campaign);
                } catch (NumberFormatException nfe) {
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER,
                            readResourceBundle("error.code.invalid.short.cut"));
                    return "redirect:/ussd-promos/create";
                }
            }
            ussdPromo.setUssdCampaigns(campaignHashMap);

            boolean isUpdate = 0 < ussdPromo.getId();
            try {
                if (isUpdate) {
                    ussdPromoService
                            .updateUssdPromo(ussdPromo.getId(), ussdPromo.getName(), ussdPromo.getUssdServiceCode(),
                                    ussdPromo.getUssdCampaigns());
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_SUCCESS,
                            readResourceBundle("promo.controller.promo.update.success"));
                } else {
                    ussdPromoService.saveUssdPromo(ussdPromo);
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_SUCCESS,
                            readResourceBundle("promo.controller.promo.create.success"));
                }
                return "redirect:/ussd-promos/";
            } catch (UssdPromoException upe) {
                if (isUpdate) {
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER,
                            readResourceBundle("promo.controller.promo.update.fail") +
                                    readResourceBundle(upe.getErrorCode().getErrorMessageKey()));
                    return "redirect:/ussd-promos/edit/" + ussdPromo.getId();
                } else {
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER,
                            readResourceBundle("promo.controller.promo.create.fail") +
                                    readResourceBundle(upe.getErrorCode().getErrorMessageKey()));
                    return "redirect:/ussd-promos/create";
                }
            }
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/500";
        }
    }

    @RequestMapping(value = "/enable/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USSD_PROMOS_CHECK)
    @ResponseBody
    public JsonResponseDto enablePromo(@PathVariable("id") long id) {
        try {
            User promoOwner = ussdPromoService.getUssdPromoById(id).getUser();

            if (!isAuthorizedUser(promoOwner))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ussdPromoService.enableUssdPromo(id);
            logger.info("Promo enabled with id {}", id);

            ResponseEntityDto responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("promo.controller.promo.enable.success"));
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/disable/{id}", method = RequestMethod.GET)
    @PreAuthorize(Permission.ROLE_EDIT_USSD_PROMOS_CHECK)
    @ResponseBody
    public JsonResponseDto disablePromo(@PathVariable("id") long id) {
        try {
            User promoOwner = ussdPromoService.getUssdPromoById(id).getUser();

            if (!isAuthorizedUser(promoOwner))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ussdPromoService.disableUssdPromo(id);
            logger.info("Promo disabled with id {}", id);

            ResponseEntityDto responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("promo.controller.promo.disable.success"));
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/delete/{id}", method = RequestMethod.GET)
    @PreAuthorize(Permission.ROLE_EDIT_USSD_PROMOS_CHECK)
    @ResponseBody
    public String deletePromo(@PathVariable("id") long id) {
        try {
            User promoOwner = ussdPromoService.getUssdPromoById(id).getUser();

            if (!isAuthorizedUser(promoOwner))
                return ERROR_FORBIDDEN;

            ussdPromoService.deleteUssdPromo(id);
            logger.info("Promo deleted with id {}", id);

            ResponseEntityDto responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("promo.controller.promo.delete.success"));
            return getJsonFormObj(responseEntityDto);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return ERROR_SERVER_PROCESS_FAILURE;
        }
    }

    @RequestMapping(value = "/view/{id}", method = RequestMethod.GET)
    public String viewDetails(@PathVariable("id") long id, ModelMap modelMap) {
        try {
            UssdPromo ussdPromo = ussdPromoService.getUssdPromoById(id);
            logger.info("Promo details requested with id {}", id);

            if (!isAuthorizedUser(ussdPromo.getUser()) || UssdPromo.DELETED.equals(ussdPromo.getStatus())) {
                return "redirect:/403";
            }
            modelMap.put("ussdPromo", ussdPromo);

            return "ussdPromo/viewPromoDetails";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/500";
        }
    }

    @RequestMapping(value = "/getAllCampaigns", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<CampaignDto> getAllCampaigns(@RequestParam("userId") int userId) {
        try {
            if (!isAuthorizedUser(getCurrentUserID()))
                return Collections.emptyList();

            User campaignUser = userService.getUserById(userId, false);

            List<Campaign> campaigns =
                    campaignService.getActiveCampaignsByUserAndCampaignType(CampaignType.VOTE, campaignUser, true);

            List<CampaignDto> campaignDtos = new ArrayList<>();
            for (Campaign campaign : campaigns) {
                campaignDtos.add(new CampaignDto(campaign.getId(), campaign.getName()));
            }

            return campaignDtos;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptyList();
        }
    }
}
