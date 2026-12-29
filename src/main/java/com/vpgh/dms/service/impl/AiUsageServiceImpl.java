package com.vpgh.dms.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vpgh.dms.model.constant.AiFeature;
import com.vpgh.dms.model.dto.response.AiUsageRes;
import com.vpgh.dms.model.dto.response.AiUsageRes.DailyRow;
import com.vpgh.dms.model.dto.response.AiUsageRes.QuestionRow;
import com.vpgh.dms.model.dto.response.AiUsageRes.UserRow;
import com.vpgh.dms.repository.ChatMessageRepository;
import com.vpgh.dms.repository.DocumentSummarizeRepository;
import com.vpgh.dms.service.AiUsageService;

@Service
public class AiUsageServiceImpl implements AiUsageService {

    private final ChatMessageRepository messageRepository;
    private final DocumentSummarizeRepository summaryRepository;

    public AiUsageServiceImpl(ChatMessageRepository messageRepository,
            DocumentSummarizeRepository summaryRepository) {
        this.messageRepository = messageRepository;
        this.summaryRepository = summaryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AiUsageRes getUsage(int days) {
        ZoneId zone = ZoneId.systemDefault();
        Instant since = LocalDate.now(zone).minusDays(days - 1L).atStartOfDay(zone).toInstant();

        List<DailyRow> daily = Stream.concat(
                messageRepository.sumUsageByDayAndModel(zone.getId(), since).stream()
                        .map(r -> DailyRow.from(AiFeature.CHAT, r)),
                summaryRepository.sumUsageByDayAndModel(zone.getId(), since).stream()
                        .map(r -> DailyRow.from(AiFeature.SUMMARIZE, r)))
                .toList();

        List<QuestionRow> questions = messageRepository.countQuestionsByDay(zone.getId(), since).stream()
                .map(r -> new QuestionRow(r.getDay(), r.getQuestions()))
                .toList();

        List<UserRow> users = Stream.concat(
                messageRepository.sumUsageByUserAndModel(since).stream()
                        .map(r -> UserRow.from(AiFeature.CHAT, r)),
                summaryRepository.sumUsageByUserAndModel(since).stream()
                        .map(r -> UserRow.from(AiFeature.SUMMARIZE, r)))
                .toList();

        return new AiUsageRes(days, daily, questions, users);
    }
}
