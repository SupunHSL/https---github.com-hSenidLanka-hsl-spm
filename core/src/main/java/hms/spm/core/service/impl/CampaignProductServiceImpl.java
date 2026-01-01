/*
 *  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 *  All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 */

package hms.spm.core.service.impl;

import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.CampaignProductService;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.orm.dao.CampaignDao;
import hms.spm.orm.dao.CampaignProductDao;
import hms.spm.orm.model.CampaignProduct;
import hms.spm.orm.model.CodeVerifyCampaign;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;


/**
 * Created by kusala on 12/9/15.
 */
@Service("campaignProdcutService")
@Transactional
public class CampaignProductServiceImpl implements CampaignProductService {

    private static final Logger logger = LoggerFactory.getLogger(CampaignProductServiceImpl.class);

    @Autowired
    CampaignProductDao campaignProductDao;

    @Autowired
    CampaignDao campaignDao;

    private Pattern campaignProductPattern;

    @PostConstruct
    private void init() {
        campaignProductPattern = Pattern.compile("^[a-zA-Z0-9]*$");
    }


    public CampaignProduct getCampaignProductByCampaignAndCode(CodeVerifyCampaign campaign, String code) {
        return campaignProductDao.findProductByCampaignAndCode(campaign, code);
    }

    public List<CampaignProduct> getActiveProductsForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code, Integer limit,
                                                              Integer offset) {
        return campaignProductDao.findActiveProductsForCampaign(codeVerifyCampaign, code, limit, offset);
    }

    public long getActiveProductCountForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code) {
        return campaignProductDao.findActiveProductCountForCampaign(codeVerifyCampaign, code);
    }

    public void createCampaignProduct(String code, Date expDate, long campaignId) {
        CodeVerifyCampaign codeVerifyCampaign = (CodeVerifyCampaign) campaignDao.findCampaignById(campaignId);

        CampaignProduct campaignProduct = new CampaignProduct();
        campaignProduct.setCode(code);
        campaignProduct.setExpiryDate(expDate);
        campaignProduct.setCodeVerifyCampaign(codeVerifyCampaign);
        campaignProduct.setProductStatus(CampaignProduct.ProductStatus.ACTIVE);
        campaignProduct.setInsertedDate(new Date());
        validateCampaignProduct(campaignProduct, null);

        CampaignProduct tempCampaignProduct = campaignProductDao
                .findProductByCampaignAndCode(campaignProduct.getCodeVerifyCampaign(), campaignProduct.getCode());
        if (tempCampaignProduct != null && tempCampaignProduct.getId() != campaignProduct.getId()) {
            throw new CampaignManagementException(ErrorCode.DUPLICATE_CAMPAIGN_PRODUCT_CODE);
        }

        campaignProductDao.save(campaignProduct);
    }

    public void updateCampaignProduct(long id, String code, Date expDate, long campaignId) {

        CampaignProduct campaignProduct = campaignProductDao.findProductById(id);

        CampaignProduct tempCampaignProduct =
                campaignProductDao.findProductByCampaignAndCode(campaignProduct.getCodeVerifyCampaign(), code);
        if (tempCampaignProduct != null && tempCampaignProduct.getId() != id) {
            throw new CampaignManagementException(ErrorCode.DUPLICATE_CAMPAIGN_PRODUCT_CODE);
        }

        campaignProduct.setCode(code);
        campaignProduct.setExpiryDate(expDate);

        validateCampaignProduct(campaignProduct, null);

        campaignProductDao.update(campaignProduct);
    }

    public void removeCampaignProduct(long id) {
        CampaignProduct campaignProduct = campaignProductDao.findProductById(id);

        campaignProduct.setProductStatus(CampaignProduct.ProductStatus.DELETED);
        campaignProductDao.update(campaignProduct);
    }

    public void enableCampaignProduct(long id) {
        CampaignProduct campaignProduct = campaignProductDao.findProductById(id);

        campaignProduct.setProductStatus(CampaignProduct.ProductStatus.ACTIVE);
        campaignProductDao.update(campaignProduct);
    }

    public void disableCampaignProduct(long id) {
        CampaignProduct campaignProduct = campaignProductDao.findProductById(id);

        campaignProduct.setProductStatus(CampaignProduct.ProductStatus.INACTIVE);
        campaignProductDao.update(campaignProduct);
    }

    public int uploadProductsCSV(MultipartFile multipartFile, Long campaignId) {

        String productsFileName = multipartFile.getOriginalFilename();
        String productsFileExtension =
                productsFileName.substring(productsFileName.lastIndexOf(".") + 1, productsFileName.length());
        String requiredExtension = "csv";

        if (!productsFileExtension.equalsIgnoreCase(requiredExtension)) {
            throw new CampaignManagementException(ErrorCode.INVALID_FILE_TYPE);
        }

        long startTime = System.nanoTime();

        FileReader fileReader = null;
        CSVParser csvParser = null;
        CodeVerifyCampaign codeVerifyCampaign = (CodeVerifyCampaign) campaignDao.findCampaignById(campaignId);

        Pattern regexPattern = null;
        if (codeVerifyCampaign.getRegexPattern() != null && !codeVerifyCampaign.getRegexPattern().isEmpty()) {
            try {
                regexPattern = Pattern.compile(codeVerifyCampaign.getRegexPattern());
            } catch (PatternSyntaxException pse) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_REGEX_PATTERN_IS_INVALID);
            }
        }

        HashSet<CampaignProduct> existingCampaignProduct =
                new HashSet<CampaignProduct>(campaignProductDao.findAllActiveProductsForCampaign(codeVerifyCampaign));
        int rowCount = 0;
        int duplicateCount = 0;
        int successCount = 0;

        try {
            fileReader = new FileReader(multipartToFile(multipartFile));
            String csvHeaderFormat = "code,expire_date";
            CSVFormat csvFormat = CSVFormat.DEFAULT.withHeader(csvHeaderFormat.split(","));
            csvParser = new CSVParser(fileReader, csvFormat);
            List csvRecords = csvParser.getRecords();

            for (Object object : csvRecords) {

                CSVRecord csvRecord = (CSVRecord) object;

                CampaignProduct campaignProduct = new CampaignProduct();
                campaignProduct.setCode(csvRecord.get("code"));

                if (csvRecord.size() == 2) {
                    Date date = convertStringToDate(csvRecord.get("expire_date"));
                    if (date == null) {
                        continue;
                    } else {
                        campaignProduct.setExpiryDate(date);
                    }
                }

                campaignProduct.setInsertedDate(new Date());
                campaignProduct.setCodeVerifyCampaign(codeVerifyCampaign);
                campaignProduct.setProductStatus(CampaignProduct.ProductStatus.ACTIVE);

                rowCount++;

                try {
                    validateCampaignProduct(campaignProduct, regexPattern);
                } catch (CampaignManagementException e) {
                    continue;
                }

                if (existingCampaignProduct.contains(campaignProduct)) {
                    duplicateCount++;
                } else {
                    campaignProduct.setId(campaignProductDao.save(campaignProduct));
                    existingCampaignProduct.add(campaignProduct);
                    successCount++;
                }
            }

        } catch (IOException e) {
            logger.error("IOException : {}", e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                fileReader.close();
                csvParser.close();
            } catch (IOException e) {
                logger.error("IOException : {}", e.getMessage());
                e.printStackTrace();
            } catch (NullPointerException e) {
                logger.error("NullPointerException : {}", e.getMessage());
                e.printStackTrace();
            }
        }

        long endTime = System.nanoTime();
        long duration = (endTime - startTime) / 1000000;
        logger.debug("Processed upload in : {} mill seconds", duration);

        if (rowCount == 0) {
            throw new CampaignManagementException(ErrorCode.EMPTY_CSV_LIST);
        }

        if (duplicateCount == rowCount) {
            throw new CampaignManagementException(ErrorCode.ALL_RECORDS_DUPLICATED);
        }

        if (successCount == 0) {
            throw new CampaignManagementException(ErrorCode.NO_VALID_RECORD_FOUND);
        }

        return successCount;
    }

    /**
     * Campaign specific regex validation is enabled if CodeVerifyCampaign regexPattern field is not null.
     * Product code will be validated against specified pattern. If the field is null setting will be considered as
     * turned off and product code will be validated against default pattern.
     *
     * @param campaignProduct                campaign product to validate
     * @param campaignSpecificProductPattern pattern to validate. If this parameter is null and setting is enabled for
     *                                       the campaign pattern will be compiled inside the method.
     */
    private void validateCampaignProduct(CampaignProduct campaignProduct, Pattern campaignSpecificProductPattern) {

        if (campaignProduct.getCode() == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_PRODUCT_CODE_IS_NULL);
        }

        if (campaignProduct.getCodeVerifyCampaign().getRegexPattern() != null &&
                !campaignProduct.getCodeVerifyCampaign().getRegexPattern().isEmpty()) {
            if (campaignSpecificProductPattern == null) {
                try {
                    campaignSpecificProductPattern = Pattern.compile(campaignProduct.getCodeVerifyCampaign().getRegexPattern());
                } catch (PatternSyntaxException pse) {
                    throw new CampaignManagementException(ErrorCode.CAMPAIGN_REGEX_PATTERN_IS_INVALID);
                }
            }
            if (!campaignSpecificProductPattern.matcher(campaignProduct.getCode()).matches()) {
                throw new CampaignManagementException(ErrorCode.INVALID_PRODUCT_CODE_FORMAT);
            }
        }

        if (!campaignProductPattern.matcher(campaignProduct.getCode()).matches()) {
            throw new CampaignManagementException(ErrorCode.INVALID_PRODUCT_CODE_FORMAT);
        }
    }

    private File multipartToFile(MultipartFile multipart) throws IllegalStateException, IOException {
        File tmpFile = new File(System.getProperty("java.io.tmpdir") +
                System.getProperty("file.separator") +
                multipart.getOriginalFilename());
        multipart.transferTo(tmpFile);
        return tmpFile;
    }

    private Date convertStringToDate(String dateString) {

        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");

        try {
            return formatter.parse(dateString);
        } catch (ParseException e) {
            return null;
        }
    }
}
