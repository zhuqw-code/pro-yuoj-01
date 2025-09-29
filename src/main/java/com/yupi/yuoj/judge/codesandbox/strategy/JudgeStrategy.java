package com.yupi.yuoj.judge.codesandbox.strategy;

import com.yupi.yuoj.judge.codesandbox.model.JudgeInfo;

/**
 * 定义策略接口【本接口作用：作为不同语言的判题基类】
 */
public interface JudgeStrategy {

    JudgeInfo doJudge(JudgeContext judgeContext);
}
