package cn.iocoder.yudao.module.platform.dal.mysql;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.platform.controller.admin.wallet.vo.PlatformWalletAccountPageReqVO;
import cn.iocoder.yudao.module.platform.dal.dataobject.PlatformWalletAccountDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlatformWalletAccountMapper extends BaseMapperX<PlatformWalletAccountDO> {
    default PlatformWalletAccountDO selectByUserIdAndScopeAppId(Long userId, Long scopeAppId) {
        return selectOne(new LambdaQueryWrapperX<PlatformWalletAccountDO>()
                .eq(PlatformWalletAccountDO::getUserId, userId)
                .eq(PlatformWalletAccountDO::getScopeAppId, scopeAppId));
    }
    default PlatformWalletAccountDO selectForUpdate(Long userId, Long scopeAppId) {
        return selectOne(new LambdaQueryWrapperX<PlatformWalletAccountDO>()
                .eq(PlatformWalletAccountDO::getUserId, userId)
                .eq(PlatformWalletAccountDO::getScopeAppId, scopeAppId).last("FOR UPDATE"));
    }
    default PageResult<PlatformWalletAccountDO> selectPage(PlatformWalletAccountPageReqVO reqVO, Long scopeAppId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PlatformWalletAccountDO>()
                .eqIfPresent(PlatformWalletAccountDO::getScopeAppId, scopeAppId)
                .eqIfPresent(PlatformWalletAccountDO::getUserId, reqVO.getUserId())
                .orderByDesc(PlatformWalletAccountDO::getId));
    }
}
