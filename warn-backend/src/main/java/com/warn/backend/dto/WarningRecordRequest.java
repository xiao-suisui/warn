package com.warn.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class WarningRecordRequest {

    @NotBlank(message = "编辑类型不能为空")
    @Size(max = 20, message = "编辑类型长度不能超过20")
    private String dataType;

    @Size(max = 20, message = "推送模块长度不能超过20")
    private String moduleType;

    @NotNull(message = "发生时间不能为空")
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

    @NotNull(message = "已推送总数不能为空")
    @Min(value = 0, message = "已推送总数不能为负数")
    private Integer pushTotal;

    @NotNull(message = "正报数量不能为空")
    @Min(value = 0, message = "正报数量不能为负数")
    private Integer correctCount;

    @NotNull(message = "误报数量不能为空")
    @Min(value = 0, message = "误报数量不能为负数")
    private Integer wrongCount;

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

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

    public Integer getPushTotal() {
        return pushTotal;
    }

    public void setPushTotal(Integer pushTotal) {
        this.pushTotal = pushTotal;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getWrongCount() {
        return wrongCount;
    }

    public void setWrongCount(Integer wrongCount) {
        this.wrongCount = wrongCount;
    }
}
