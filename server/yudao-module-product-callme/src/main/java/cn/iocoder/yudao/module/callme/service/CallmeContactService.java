package cn.iocoder.yudao.module.callme.service;

import cn.iocoder.yudao.module.callme.controller.app.contact.vo.AppCallmeContactRespVO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeAiContactDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeDeviceDO;
import cn.iocoder.yudao.module.callme.dal.dataobject.CallmeNumberDO;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeAiContactMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeDeviceMapper;
import cn.iocoder.yudao.module.callme.dal.mysql.CallmeNumberMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.callme.enums.CallmeConstants.STATUS_ENABLED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CONTACT_DISABLED;
import static cn.iocoder.yudao.module.callme.enums.ErrorCodeConstants.CONTACT_NOT_EXISTS;

@Service
@Validated
public class CallmeContactService {

    @Resource
    private CallmeAiContactMapper contactMapper;
    @Resource
    private CallmeNumberMapper numberMapper;
    @Resource
    private CallmeDeviceMapper deviceMapper;

    public List<AppCallmeContactRespVO> getContactList(Long ownerUserId) {
        return contactMapper.selectListByOwnerUserId(ownerUserId).stream()
                .map(this::toResp)
                .toList();
    }

    /**
     * Returns one contact only when it belongs to the supplied user. The same
     * error is used for a missing and a foreign id to avoid an ownership leak.
     */
    public AppCallmeContactRespVO getContact(Long ownerUserId, Long id) {
        return toResp(validateOwnedContact(ownerUserId, id));
    }

    public CallmeAiContactDO validateOwnedContact(Long ownerUserId, Long id) {
        CallmeAiContactDO contact = findOwnedContact(ownerUserId, id);
        if (contact == null) {
            throw exception(CONTACT_NOT_EXISTS);
        }
        return contact;
    }

    /**
     * Validates a contact for operations that can create new communication.
     * Details for a disabled contact remain readable, but sends are rejected.
     */
    public CallmeAiContactDO validateOwnedActiveContact(Long ownerUserId, Long id) {
        CallmeAiContactDO contact = validateOwnedContact(ownerUserId, id);
        if (contact.getStatus() != null && !Objects.equals(contact.getStatus(), STATUS_ENABLED)) {
            throw exception(CONTACT_DISABLED);
        }
        return contact;
    }

    /** Returns an owned contact, or {@code null} when it is missing/deleted. */
    public CallmeAiContactDO findOwnedContact(Long ownerUserId, Long id) {
        return contactMapper.selectByIdAndOwnerUserId(id, ownerUserId);
    }

    private AppCallmeContactRespVO toResp(CallmeAiContactDO contact) {
        CallmeNumberDO number = numberMapper.selectById(contact.getNumberId());
        CallmeDeviceDO device = deviceMapper.selectById(contact.getDeviceId());
        AppCallmeContactRespVO resp = new AppCallmeContactRespVO();
        resp.setId(contact.getId());
        resp.setDisplayName(contact.getDisplayName());
        resp.setAvatarUrl(contact.getAvatarUrl());
        resp.setDescription(contact.getDescription());
        if (number != null) {
            resp.setNumber(number.getNumberCode());
        }
        if (device != null) {
            resp.setDeviceId(device.getId());
            resp.setDeviceName(device.getName());
            resp.setAgentType(device.getAgentType());
            resp.setDeviceStatus(device.getStatus());
            resp.setLastHeartbeatTime(device.getLastHeartbeatTime());
        }
        return resp;
    }
}
