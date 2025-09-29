package com.yupi.yuoj.judge.codesandbox;

import com.yupi.yuoj.judge.codesandbox.impl.ExampleCodeSandBox;
import com.yupi.yuoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.yuoj.judge.codesandbox.model.ExecuteCodeResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CodeSandBoxTest {

    @Value("${codeSandBox.type:example}")   // 读取yml文件获取用户设置的代码沙箱类型，并设置默认值
    private String type;

    /**
     * 对下面代码进行增强，提高代码通用性
     */
    @Test
    void executeCodeByProxy() {
        // 获取到代码沙箱
        CodeSandBox codeSandBox = CodeSandBoxFactory.newInstance(type);
        CodeSandBoxProxy codeSandBoxProxy = new CodeSandBoxProxy(codeSandBox);
        // 创建喂给代码沙箱的参数
        String code = "public class Main {\n" +
                "    public static void main(String[] args) {\n" +
                "        int a = Integer.parseInt(args[0]);\n" +
                "        int b = Integer.parseInt(args[1]);\n" +
                "        System.out.println(\"结果：\" + (a + b));\n" +
                "    }\n" +
                "}\n";
        String language = "java";
        List<String> inputList = Arrays.asList("1 2", "3 4");
        ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                .code(code)
                .language(language)
                .inputList(inputList)
                .build();
        // 执行代码获取结果
        ExecuteCodeResponse executeCodeResponse = codeSandBoxProxy.executeCode(executeCodeRequest);
    }

    /**
     * 测试简单工厂 + 动态获取参数来常见代码沙箱
     */
    @Test
    void executeCodeByYml() {
        // 获取到代码沙箱
        CodeSandBox codeSandBox = CodeSandBoxFactory.newInstance(type);
        // 创建喂给代码沙箱的参数
        String code = "int mian(){cin >> a; cout << a;}";
        String language = "java";
        List<String> inputList = Arrays.asList("1 2", "3, 4");
        ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                .code(code)
                .language(language)
                .inputList(inputList)
                .build();
        // 执行代码获取结果
        ExecuteCodeResponse executeCodeResponse = codeSandBox.executeCode(executeCodeRequest);
    }

    @Test
    void executeCode() {
        // 获取到代码沙箱
        Scanner sc = new Scanner(System.in);
        String type = sc.nextLine();
        CodeSandBox codeSandBox = CodeSandBoxFactory.newInstance(type);
        // 创建喂给代码沙箱的参数
        String code = "int mian(){cin >> a; cout << a;}";
        String language = "java";
        List<String> inputList = Arrays.asList("1 2", "3, 4");
        ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                .code(code)
                .language(language)
                .inputList(inputList)
                .build();
        // 执行代码获取结果
        ExecuteCodeResponse executeCodeResponse = codeSandBox.executeCode(executeCodeRequest);
        // 判断是否为空
        Assertions.assertNotNull(executeCodeResponse);
    }

    public static void main(String[] args) {
        // 获取到代码沙箱
        Scanner sc = new Scanner(System.in);
        while (sc.hasNext()) {
            String type = sc.next();
            CodeSandBox codeSandBox = CodeSandBoxFactory.newInstance(type);
            // 创建喂给代码沙箱的参数
            String code = "int mian(){cin >> a; cout << a;}";
            String language = "java";
            List<String> inputList = Arrays.asList("1 2", "3, 4");
            ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                    .code(code)
                    .language(language)
                    .inputList(inputList)
                    .build();
            // 执行代码获取结果
            ExecuteCodeResponse executeCodeResponse = codeSandBox.executeCode(executeCodeRequest);
        }
    }
}