package com.xianjin.spm.message.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.message.dto.FeishuCardMessageRequest;
import com.xianjin.spm.message.dto.FeishuCardMessageResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.feishu.FeishuCardSendCommand;
import com.xianjin.spm.message.feishu.FeishuCardSendResult;
import com.xianjin.spm.message.feishu.FeishuMessageAdapter;
import com.xianjin.spm.message.repository.MessageRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final FeishuMessageAdapter feishuMessageAdapter;

    public MessageService(MessageRepository messageRepository, FeishuMessageAdapter feishuMessageAdapter) {
        this.messageRepository = messageRepository;
        this.feishuMessageAdapter = feishuMessageAdapter;
    }

    public List<FeishuMessageRecordResponse> messages(Long userId) {
        return messageRepository.findMessages(requireUserId(userId));
    }

    public Long unreadCount(Long userId) {
        return messageRepository.countUnread(requireUserId(userId));
    }

    public List<FeishuMessageRecordResponse> feishuMessageRecords() {
        return messageRepository.findFeishuMessageRecords();
    }

    public FeishuCardMessageResponse sendFeishuCard(FeishuCardMessageRequest request) {
        requireUserId(request.receiverUserId());
        FeishuCardSendResult result = feishuMessageAdapter.sendCard(new FeishuCardSendCommand(
                request.receiverUserId(), request.title(), request.content(), request.cardJson()));
        return messageRepository.createFeishuCardMessage(request, result);
    }

    private Long requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(401, "missing user context");
        }
        return userId;
    }
}
