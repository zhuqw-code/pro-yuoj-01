package com.yupi.yuoj.judge.codesandbox;

import com.yupi.yuoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.yuoj.judge.codesandbox.model.ExecuteCodeResponse;

/**
 * 静态代理模式
 * Proxy类
 */
public class CodeSandBoxProxy implements CodeSandBox {
    // 获取到当前调用代理类的对象，便于之后执行目标方法
    private CodeSandBox codeSandBox;

    public CodeSandBoxProxy(CodeSandBox codeSandBox) {
        this.codeSandBox = codeSandBox;
    }

    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        System.out.println("执行前的日志信息");
        // 具体是那个对象执行这个方法呢？
        // 我们需要获取到被调用者
        ExecuteCodeResponse executeCodeResponse = codeSandBox.executeCode(executeCodeRequest);
        System.out.println("执行后的日志信息");
        return executeCodeResponse;
    }
}
