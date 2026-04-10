package com.warn.backend.controller;

import com.warn.backend.common.ApiResponse;
import com.warn.backend.dto.DispatchWarningRequest;
import com.warn.backend.dto.PushWarningRequest;
import com.warn.backend.dto.WarningRecordRequest;
import com.warn.backend.entity.WarningRecord;
import com.warn.backend.repository.WarningRecordRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/warnings")
@CrossOrigin(origins = "*")
public class WarningRecordController {

    private final WarningRecordRepository warningRecordRepository;

    public WarningRecordController(WarningRecordRepository warningRecordRepository) {
        this.warningRecordRepository = warningRecordRepository;
    }

    @GetMapping
    public ApiResponse<List<WarningRecord>> list() {
        return ApiResponse.success(warningRecordRepository.findAllByOrderByOccurredAtDescIdDesc());
    }

    @GetMapping("/dispatch")
    public ApiResponse<List<WarningRecord>> listDispatch() {
        return ApiResponse.success(warningRecordRepository.findAllByDataTypeOrderByOccurredAtDescIdDesc("DISPATCH"));
    }

    @GetMapping("/push")
    public ApiResponse<List<WarningRecord>> listPush() {
        return ApiResponse.success(warningRecordRepository.findAllByDataTypeOrderByOccurredAtDescIdDesc("PUSH"));
    }

    @GetMapping("/{id}")
    public ApiResponse<WarningRecord> detail(@PathVariable Long id) {
        WarningRecord record = warningRecordRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        return ApiResponse.success(record);
    }

    @PostMapping
    public ApiResponse<WarningRecord> create(@Valid @RequestBody WarningRecordRequest request) {
        WarningRecord record = new WarningRecord();
        fillEntity(record, request);
        WarningRecord saved = warningRecordRepository.save(record);
        return ApiResponse.success(saved);
    }

    @PostMapping("/dispatch")
    public ApiResponse<WarningRecord> createDispatch(@Valid @RequestBody DispatchWarningRequest request) {
        WarningRecord record = new WarningRecord();
        fillDispatchEntity(record, request);
        WarningRecord saved = warningRecordRepository.save(record);
        return ApiResponse.success(saved);
    }

    @PostMapping("/push")
    public ApiResponse<WarningRecord> createPush(@Valid @RequestBody PushWarningRequest request) {
        WarningRecord record = new WarningRecord();
        fillPushEntity(record, request);
        WarningRecord saved = warningRecordRepository.save(record);
        return ApiResponse.success(saved);
    }

    @PutMapping("/{id}")
    public ApiResponse<WarningRecord> update(@PathVariable Long id, @Valid @RequestBody WarningRecordRequest request) {
        WarningRecord record = warningRecordRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        fillEntity(record, request);
        WarningRecord saved = warningRecordRepository.save(record);
        return ApiResponse.success(saved);
    }

    @PutMapping("/dispatch/{id}")
    public ApiResponse<WarningRecord> updateDispatch(@PathVariable Long id, @Valid @RequestBody DispatchWarningRequest request) {
        WarningRecord record = warningRecordRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        if (!"DISPATCH".equals(record.getDataType())) {
            throw new IllegalArgumentException("该记录不是预警下发类型");
        }
        fillDispatchEntity(record, request);
        WarningRecord saved = warningRecordRepository.save(record);
        return ApiResponse.success(saved);
    }

    @PutMapping("/push/{id}")
    public ApiResponse<WarningRecord> updatePush(@PathVariable Long id, @Valid @RequestBody PushWarningRequest request) {
        WarningRecord record = warningRecordRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        if (!"PUSH".equals(record.getDataType())) {
            throw new IllegalArgumentException("该记录不是预警推送类型");
        }
        fillPushEntity(record, request);
        WarningRecord saved = warningRecordRepository.save(record);
        return ApiResponse.success(saved);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        if (!warningRecordRepository.existsById(id)) {
            throw new IllegalArgumentException("记录不存在");
        }
        warningRecordRepository.deleteById(id);
        return ApiResponse.success(true);
    }

    private void fillEntity(WarningRecord record, WarningRecordRequest request) {
        String dataType = request.getDataType();
        if (!"DISPATCH".equals(dataType) && !"PUSH".equals(dataType)) {
            throw new IllegalArgumentException("编辑类型仅支持 DISPATCH 或 PUSH");
        }

        if ("PUSH".equals(dataType)) {
            String moduleType = request.getModuleType();
            if (!"BORDER".equals(moduleType) && !"ANTI".equals(moduleType)) {
                throw new IllegalArgumentException("预警推送必须选择出入境或反恐模块");
            }
            record.setModuleType(moduleType);
        } else {
            record.setModuleType(null);
        }

        record.setDataType(dataType);
        record.setOccurredAt(request.getOccurredAt());
        record.setTotalCount(request.getTotalCount());
        record.setSentCount(request.getSentCount());
        record.setFeedbackCount(request.getFeedbackCount());
        record.setNoFeedbackCount(request.getNoFeedbackCount());
        record.setPushTotal(request.getPushTotal());
        record.setCorrectCount(request.getCorrectCount());
        record.setWrongCount(request.getWrongCount());
    }

    private void fillDispatchEntity(WarningRecord record, DispatchWarningRequest request) {
        record.setDataType("DISPATCH");
        record.setModuleType(null);
        record.setOccurredAt(request.getOccurredAt());
        record.setTotalCount(request.getTotalCount());
        record.setSentCount(request.getSentCount());
        record.setFeedbackCount(request.getFeedbackCount());
        record.setNoFeedbackCount(request.getNoFeedbackCount());
        record.setPushTotal(0);
        record.setCorrectCount(0);
        record.setWrongCount(0);
    }

    private void fillPushEntity(WarningRecord record, PushWarningRequest request) {
        String moduleType = request.getModuleType();
        if (!"BORDER".equals(moduleType) && !"ANTI".equals(moduleType)) {
            throw new IllegalArgumentException("预警推送必须选择出入境或反恐模块");
        }
        record.setDataType("PUSH");
        record.setModuleType(moduleType);
        record.setOccurredAt(request.getOccurredAt());
        record.setTotalCount(0);
        record.setSentCount(0);
        record.setFeedbackCount(0);
        record.setNoFeedbackCount(0);
        record.setPushTotal(request.getPushTotal());
        record.setCorrectCount(request.getCorrectCount());
        record.setWrongCount(request.getWrongCount());
    }
}
