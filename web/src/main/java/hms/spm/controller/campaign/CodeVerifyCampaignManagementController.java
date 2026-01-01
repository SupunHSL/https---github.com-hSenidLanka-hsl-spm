/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 10/14/16 5:15 PM
 */

package hms.spm.controller.campaign;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.CampaignProductService;
import hms.spm.core.service.CampaignService;
import hms.spm.orm.dto.CampaignProductDto;
import hms.spm.orm.dto.JsonResponseDto;
import hms.spm.orm.dto.ObjectListWrapperDto;
import hms.spm.orm.dto.ResponseEntityDto;
import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("campaign-manager/code-verify-campaign")
public class CodeVerifyCampaignManagementController extends CampaignManagementController {

    private static final Logger logger = LoggerFactory.getLogger(CodeVerifyCampaignManagementController.class);

    @Autowired
    private CampaignService campaignService;

    @Autowired
    private CampaignProductService campaignProductService;

    @RequestMapping(value = "/admin/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByAdmin(@ModelAttribute CodeVerifyCampaign currentCampaign,
                                        @RequestParam("daterange") String dateRange,
                                        ModelMap modelMap,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (!isAdmin()) {
                return "redirect:/403";
            }

            return saveCampaignByAdmin(currentCampaign, dateRange, modelMap, redirectAttributes);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/user/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByUser(@ModelAttribute("currentCampaign") CodeVerifyCampaign currentCampaign,
                                       @RequestParam("daterange") String dateRange,
                                       RedirectAttributes redirectAttributes) {
        try {
            return saveCampaignByUser(currentCampaign, dateRange, redirectAttributes, CampaignType.CODE_VERIFY);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }


    @RequestMapping(value = "/products/json-data/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getCampaignProductsJsonData(@PathVariable("id") long id, @RequestParam("limit") int limit,
                                              @RequestParam("offset") int offset,
                                              @RequestParam(required = false, value = "search") String code) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(id);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            CodeVerifyCampaign codeVerifyCampaign = (CodeVerifyCampaign) campaignService.getCampaignById(id);

            List<CampaignProduct> campaignProducts = campaignProductService.getActiveProductsForCampaign(
                    codeVerifyCampaign, code, limit, offset);

            List<CampaignProductDto> campaignProductDtos = new ArrayList<>();
            for (CampaignProduct campaignProduct : campaignProducts) {
                CampaignProductDto campaignProductDto = new CampaignProductDto(campaignProduct.getId(),
                        campaignProduct.getCode(), campaignProduct.getProductStatus(),
                        campaignProduct.getInsertedDate(),
                        campaignProduct.getExpiryDate(), changeDateFormat(campaignProduct.getExpiryDate()));

                campaignProductDtos.add(campaignProductDto);
            }

            return new ObjectListWrapperDto(campaignProductService.getActiveProductCountForCampaign(codeVerifyCampaign, code),
                    campaignProductDtos);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "products/create", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto addCampaignProduct(@RequestParam(value = "code") String code, @RequestParam("expDate") String expDate,
                                     @RequestParam("campaignId") long campaignId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                campaignProductService.createCampaignProduct(code, convertStringToDate(expDate), campaignId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.campaign.product.create.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.product.create.fail") + " " +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "products/update", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto updateCampaignProduct(@RequestParam(value = "productId") long id,
                                        @RequestParam(value = "code") String code,
                                        @RequestParam("expDate") String expDate,
                                        @RequestParam("campaignId") long campaignId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                campaignProductService.updateCampaignProduct(id, code, convertStringToDate(expDate), campaignId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("campaign.controller.campaign.product.update.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.product.update.fail") + " " +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "products/delete/{campaignId}/{productId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto deleteCampaignProduct(@PathVariable("campaignId") long campaignId,
                                        @PathVariable("productId") long productId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                campaignProductService.removeCampaignProduct(productId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("campaign.controller.campaign.product.delete.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.product.delete.fail") + " " +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "products/enable/{campaignId}/{productId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto enableCampaignProduct(@PathVariable("campaignId") long campaignId,
                                        @PathVariable("productId") long productId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                campaignProductService.enableCampaignProduct(productId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("campaign.controller.campaign.product.enable.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.product.enable.fail") + " " +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "products/disable/{campaignId}/{productId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto disableCampaignProduct(@PathVariable("campaignId") long campaignId,
                                         @PathVariable("productId") long productId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                campaignProductService.disableCampaignProduct(productId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("campaign.controller.campaign.product.disable.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.product.disable.fail") +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "products/upload/{campaignId}", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto uploadProducts(@RequestParam("productsFile") MultipartFile productsFile,
                                 @PathVariable("campaignId") long campaignId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;
            try {
                int successCount = campaignProductService.uploadProductsCSV(productsFile, campaignId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        successCount + " " +
                                readResourceBundle("campaign.controller.campaign.product.csv.upload.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.product.csv.upload.fail") + " " +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }
}
