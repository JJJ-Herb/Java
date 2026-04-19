package com.exam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.dto.ExamPaperResponse;
import com.exam.dto.ExamRecordDetailResponse;
import com.exam.dto.ExamStartResponse;
import com.exam.dto.ExamSubmitRequest;
import com.exam.dto.ExamSubmitResultResponse;
import com.exam.entity.Exam;
import com.exam.entity.ExamRecord;

public interface EmployeeExamService {

    Page<Exam> pagePublished(long current, long size);

    ExamPaperResponse getPaper(Long examId);

    ExamStartResponse startExam(Long examId, Long userId);

    ExamSubmitResultResponse submit(ExamSubmitRequest request, Long userId);

    Page<ExamRecord> myRecords(long current, long size, Long userId);

    ExamRecordDetailResponse recordDetail(Long recordId, Long userId);
}
