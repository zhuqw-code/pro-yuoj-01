package com.yupi.yuoj.model.dto.question;

import lombok.Data;

/**
 * 该类为包装类，用来标识前后端数据传输中一些特殊的类型。如JudgeCase/JudgeConfig
 */
@Data
public class JudgeCase {

    /**
     * 输入
     */
    private String input;

    /**
     * 输出
     */
    private String output;
}
