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

package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.CampaignProductDao;
import hms.spm.orm.model.Campaign;
import hms.spm.orm.model.CampaignProduct;
import hms.spm.orm.model.CodeVerifyCampaign;
import org.hibernate.Criteria;
import org.hibernate.NonUniqueObjectException;
import org.hibernate.Session;
import org.hibernate.criterion.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Created by kusala on 12/9/15.
 */
@Repository("campaignProductDao")
public class CampaignProductDaoImpl extends UniversalDaoImpl<CampaignProduct> implements CampaignProductDao {

    Logger logger = LoggerFactory.getLogger(CampaignProductDaoImpl.class);

    public CampaignProduct findProductByCampaignAndCode(CodeVerifyCampaign codeVerifyCampaign, String code) {

        Session session = getCurrentSession();

        try {
            return (CampaignProduct) session.createCriteria(CampaignProduct.class).add(Restrictions.eq("codeVerifyCampaign",
                    codeVerifyCampaign)).add(Restrictions.eq("code", code))
                    .add(Restrictions.ne("productStatus", CampaignProduct.ProductStatus.DELETED)).uniqueResult();
        } catch (NonUniqueObjectException nue) {
            logger.error("Database integrity failed ", nue);
            return (CampaignProduct) session.createCriteria(CampaignProduct.class).add(Restrictions.eq("codeVerifyCampaign",
                    codeVerifyCampaign)).add(Restrictions.eq("code", code))
                    .add(Restrictions.ne("productStatus", CampaignProduct.ProductStatus.DELETED)).list().get(0);
        }
    }

    public CampaignProduct findProductById(long id) {
        Session session = getCurrentSession();

        return (CampaignProduct) session.createCriteria(CampaignProduct.class)
                .add(Restrictions.eq("id", id)).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignProduct> findAllProductsForCampaign(Campaign campaign) {
        Session session = getCurrentSession();
        return session.createCriteria(CampaignProduct.class).add(Restrictions.eq("codeVerifyCampaign", campaign))
                .list();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignProduct> findAllActiveProductsForCampaign(CodeVerifyCampaign codeVerifyCampaign) {
        Session session = getCurrentSession();
        return session.createCriteria(CampaignProduct.class)
                .add(Restrictions.eq("codeVerifyCampaign", codeVerifyCampaign))
                .add(Restrictions.ne("productStatus", CampaignProduct.ProductStatus.DELETED)).setResultTransformer(
                        CriteriaSpecification.DISTINCT_ROOT_ENTITY).list();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignProduct> findActiveProductsForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code, Integer limit,
                                                               Integer offset) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(CampaignProduct.class)
                .add(Restrictions.eq("codeVerifyCampaign", codeVerifyCampaign)).add(
                Restrictions.ne("productStatus", CampaignProduct.ProductStatus.DELETED))
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);

        if (code != null && !code.isEmpty()) {
            criteria.add(Restrictions.like("code", code, MatchMode.ANYWHERE));
        }

        if (limit != null) {
            criteria.setMaxResults(limit);
        }

        if (offset != null) {
            criteria.setFirstResult(offset);
        }

        return criteria.list();

    }

    public long findActiveProductCountForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(CampaignProduct.class).setProjection(Projections.rowCount())
                .add(Restrictions.eq("codeVerifyCampaign", codeVerifyCampaign))
                .add(Restrictions.ne("productStatus", CampaignProduct.ProductStatus.DELETED))
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);

        if (code != null && !code.isEmpty()) {
            criteria.add(Restrictions.like("code", code, MatchMode.ANYWHERE));
        }

        return (Long) criteria.uniqueResult();

    }
}
