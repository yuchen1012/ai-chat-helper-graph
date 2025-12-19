package com.ai.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

public class EnhanceJokeQualityNode implements NodeAction {
  private final ChatClient chatClient;

  public EnhanceJokeQualityNode(ChatClient chatClient) {
    this.chatClient = chatClient;
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    // 从State中获取需要翻译的句子
    String joke = state.value("joke", "");
    // 把句子交给大模型进行翻译
    PromptTemplate promptTemplate = new PromptTemplate("你是一个笑话优化专家，你 能够优化笑话，让它更加搞笑" +
      "要求只返回翻译的结果不要返回其他信息。要优化的笑话：{joke}");
    promptTemplate.add("joke", joke);
    String newJoke = this.chatClient.prompt().user(promptTemplate.render()).call().content();

    // 将大模型造翻译后的句子存入State
    return Map.of("newJoke", newJoke.trim());
  }
}
