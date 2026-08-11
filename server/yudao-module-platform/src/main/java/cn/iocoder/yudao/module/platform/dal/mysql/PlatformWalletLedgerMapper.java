package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.wallet.vo.PlatformWalletLedgerPageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformWalletLedgerDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlatformWalletLedgerMapper extends BaseMapperX<PlatformWalletLedgerDO> {
    default PlatformWalletLedgerDO selectByIdempotencyKey(String idempotencyKey) {
        return selectOne(PlatformWalletLedgerDO::getIdempotencyKey, idempotencyKey);
    }
    default PageResult<PlatformWalletLedgerDO> selectPage(PlatformWalletLedgerPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformWalletLedgerDO>()
                .eqIfPresent(PlatformWalletLedgerDO::getAppId, reqVO.getAppId())
                .eqIfPresent(PlatformWalletLedgerDO::getUserId, reqVO.getUserId())
                .eqIfPresent(PlatformWalletLedgerDO::getBizType, reqVO.getBizType())
                .orderByDesc(PlatformWalletLedgerDO::getId));
    }
}
