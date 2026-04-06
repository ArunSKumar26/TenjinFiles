package com.yethi.tenjin.plugins;

import com.yethi.tenjin.executor.ActionResult;
import com.yethi.tenjin.sdk.tasks.Task;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskRequest;
import com.yethi.tenjin.sdk.tasks.models.ExecuteTaskResponse;
import com.yethi.tenjin.utilities.ObjectMapperUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SamplePlugin implements Task {
    @Override
    public ExecuteTaskResponse execute(ExecuteTaskRequest request) {
        log.info("Sample plugin task payload --> {}", request.getData());
        log.info("Plugin task executed!!");


        ExecuteTaskResponse response = ObjectMapperUtils.map(request, ExecuteTaskResponse.class);
        response.setRemarks("Action completed successfully!");
        response.setResult(ActionResult.S);
        return response;
    }
}
