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

package hms.spm.ussd.menu.service;

import hms.spm.ussd.menu.model.UssdScreen;
import hms.spm.ussd.menu.model.UssdScreenFlow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class UssdScreenServiceImpl implements UssdScreenService{
    private static final Logger logger = LoggerFactory.getLogger(UssdScreenServiceImpl.class);

    private Map<Long, UssdScreen> ussdScreenMap;

    @Override
    public Map<Long, UssdScreen> loadUssdScreens() {
        UssdScreenFlow ussdScreenFlow = unmarshal();

        if(ussdScreenFlow != null){
            ussdScreenMap = new HashMap();
            for (UssdScreen ussdScreen : ussdScreenFlow.getUssdScreenList()) {
                ussdScreenMap.put(ussdScreen.getId(), ussdScreen);
            }
        }
        return ussdScreenMap;
    }

    private UssdScreenFlow unmarshal(){
        UssdScreenFlow ussdScreenFlow = null;
        try {
            File file = new ClassPathResource("ussd-menu.xml").getFile();
            JAXBContext jaxbContext = JAXBContext.newInstance(UssdScreenFlow.class);

            Unmarshaller jaxbUnmarshaller = jaxbContext.createUnmarshaller();
            ussdScreenFlow = (UssdScreenFlow) jaxbUnmarshaller.unmarshal(file);
        } catch (JAXBException e) {
            logger.error("Error while parsing the ussd-menu configaration file: " + e.getMessage());
        }catch (IOException io){
            logger.error("Error while retrieving ussd-menu configuration file: " + io.getMessage());
            io.printStackTrace();
        }

        return ussdScreenFlow;
    }

    public UssdScreen getUssdScreenById(long id) {
        if(ussdScreenMap == null || ussdScreenMap.isEmpty()){
            loadUssdScreens();
        }

        UssdScreen ussdScreen = null;
        if (ussdScreenMap != null && !ussdScreenMap.isEmpty()) {
            ussdScreen = ussdScreenMap.get(id);
        }

        return ussdScreen;
    }
}
