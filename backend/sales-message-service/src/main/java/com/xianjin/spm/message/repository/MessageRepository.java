package com.xianjin.spm.message.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.message.dto.FeishuCardMessageRequest;
import com.xianjin.spm.message.dto.FeishuCardMessageResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.entity.MessageRecord;
import com.xianjin.spm.message.feishu.FeishuCardSendResult;
import com.xianjin.spm.message.mapper.MessageRecordMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class MessageRepository {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MessageRecordMapper messageRecordMapper;

    public MessageRepository(MessageRecordMapper messageRecordMapper) {
        this.messageRecordMapper = messageRecordMapper;
    }

    public List<FeishuMessageRecordResponse> findMessages(Long userId) {
        LambdaQueryWrapper<MessageRecord> wrapper = new LambdaQueryWrapper<MessageRecord>()
                .eq(MessageRecord::getReceiverUserId, userId)
                .orderByDesc(MessageRecord::getCreateTime)
                .last("limit 100");
        return messageRecordMapper.selectList(wrapper).stream().map(this::toResponse).toList();
    }

    public Long countUnread(Long userId) {
        LambdaQueryWrapper<MessageRecord> wrapper = new LambdaQueryWrapper<MessageRecord>()
                .eq(MessageRecord::getReceiverUserId, userId)
                .eq(MessageRecord::getSendStatus, 0);
        return messageRecordMapper.selectCount(wrapper);
    }

    public List<FeishuMessageRecordResponse> findFeishuMessageRecords() {
        LambdaQueryWrapper<MessageRecord> wrapper = new LambdaQueryWrapper<MessageRecord>()
                .eq(MessageRecord::getChannel, 1)
                .orderByDesc(MessageRecord::getCreateTime)
                .last("limit 100");
        return messageRecordMapper.selectList(wrapper).stream().map(this::toResponse).toList();
    }

    public FeishuCardMessageResponse createFeishuCardMessage(FeishuCardMessageRequest request, FeishuCardSendResult result) {
        MessageRecord record = new MessageRecord();
        record.setTemplateCode(hasText(request.templateCode()) ? request.templateCode().trim() : "FEISHU_CARD");
        record.setReceiverUserId(request.receiverUserId());
        record.setChannel(1);
        record.setTitle(request.title().trim());
        record.setContent(cardContent(request));
        record.setSendStatus(result.success() ? 1 : 2);
        record.setSendTime(result.success() ? LocalDateTime.now() : null);
        record.setErrorMessage(result.errorMessage());
        messageRecordMapper.insert(record);
        return new FeishuCardMessageResponse(
                record.getId(),
                record.getReceiverUserId(),
                record.getTitle(),
                record.getSendStatus(),
                result.mock(),
                result.externalId());
    }

    private FeishuMessageRecordResponse toResponse(MessageRecord r) {
        String createTime = r.getCreateTime() == null ? null : r.getCreateTime().format(DATE_TIME_FMT);
        return new FeishuMessageRecordResponse(
                r.getId(), r.getReceiverUserId(), r.getTitle(), r.getContent(), r.getSendStatus(), createTime);
    }

    private String cardContent(FeishuCardMessageRequest request) {
        if (hasText(request.cardJson())) {
            return request.cardJson().trim();
        }
        return request.content().trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
