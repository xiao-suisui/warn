package com.warn.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class DispatchWarningRequest {

    @NotNull(message = "时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate occurredAt;

    @NotNull(message = "总预警数量不能为空")
    @Min(value = 0, message = "总预警数量不能为负数")
    private Integer totalCount;

    @NotNull(message = "已下发数量不能为空")
    @Min(value = 0, message = "已下发数量不能为负数")
    private Integer sentCount;

    @NotNull(message = "下级反馈数量不能为空")
    @Min(value = 0, message = "下级反馈数量不能为负数")
    private Integer feedbackCount;

    @NotNull(message = "未反馈数量不能为空")
    @Min(value = 0, message = "未反馈数量不能为负数")
    private Integer noFeedbackCount;

    public LocalDate getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDate occurredAt) {
        this.occurredAt = occurredAt;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getSentCount() {
        return sentCount;
    }

    public void setSentCount(Integer sentCount) {
        this.sentCount = sentCount;
    }

    public Integer getFeedbackCount() {
        return feedbackCount;
    }

    public void setFeedbackCount(Integer feedbackCount) {
        this.feedbackCount = feedbackCount;
    }

    public Integer getNoFeedbackCount() {
        return noFeedbackCount;
    }

    public void setNoFeedbackCount(Integer noFeedbackCount) {
        this.noFeedbackCount = noFeedbackCount;
    }
}
