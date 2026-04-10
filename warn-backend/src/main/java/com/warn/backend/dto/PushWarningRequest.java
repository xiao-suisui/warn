package com.warn.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class PushWarningRequest {

    @NotNull(message = "时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate occurredAt;

    @NotBlank(message = "推送模块不能为空")
    @Size(max = 20, message = "推送模块长度不能超过20")
    private String moduleType;

    @NotNull(message = "已推送总数不能为空")
    @Min(value = 0, message = "已推送总数不能为负数")
    private Integer pushTotal;

    @NotNull(message = "正报数量不能为空")
    @Min(value = 0, message = "正报数量不能为负数")
    private Integer correctCount;

    @NotNull(message = "误报数量不能为空")
    @Min(value = 0, message = "误报数量不能为负数")
    private Integer wrongCount;

    public LocalDate getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDate occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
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
