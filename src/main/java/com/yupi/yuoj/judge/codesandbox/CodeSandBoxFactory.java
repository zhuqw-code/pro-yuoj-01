package com.yupi.yuoj.judge.codesandbox;

import com.yupi.yuoj.judge.codesandbox.impl.ExampleCodeSandBox;
import com.yupi.yuoj.judge.codesandbox.impl.RemoteCodeSandBox;
import com.yupi.yuoj.judge.codesandbox.impl.ThirdCodeSandBox;
import org.springframework.stereotype.Component;

/**
 * 简单工厂类，创建代码沙箱
 */
@Component
public class CodeSandBoxFactory {

    /**
     * 创建代码沙箱
     *
     * @return
     */
    public static CodeSandBox newInstance(String type) {
        switch (type) {
            case "example":
                return new ExampleCodeSandBox();
            case "remote":
                return new RemoteCodeSandBox();
            case "third":
                return new ThirdCodeSandBox();
            default:
                throw new IllegalArgumentException("输入的判题系统错误");
        }
    }
}
