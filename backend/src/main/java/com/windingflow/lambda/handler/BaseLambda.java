package com.windingflow.lambda.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/3/24
 */
public interface BaseLambda {

    String ADD = "add";

    String PAGE = "page";

    Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    ObjectMapper objectMapper = new ObjectMapper();

}
