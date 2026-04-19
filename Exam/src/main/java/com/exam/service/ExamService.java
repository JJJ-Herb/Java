package com.exam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.dto.ExamDetailManagerResponse;
import com.exam.dto.ExamRequest;
import com.exam.dto.QuestionSaveDto;
import com.exam.entity.Exam;

import java.util.List;

public interface ExamService extends IService<Exam> {

    Long create(ExamRequest req, Long publisherId);

    void update(Long id, ExamRequest req, Long publisherId);

    void delete(Long id, Long publisherId);

    void publish(Long id, boolean published, Long publisherId);

    Page<Exam> pageMine(long current, long size, Long publisherId);

    Exam getOwnedOrThrow(Long id, Long publisherId);

    void replaceQuestions(Long examId, List<QuestionSaveDto> questions, Long publisherId);

    ExamDetailManagerResponse getManagerDetail(Long id, Long publisherId);
}
