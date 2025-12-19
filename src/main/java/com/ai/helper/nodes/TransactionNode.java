package com.ai.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

public class TransactionNode implements NodeAction {
  private final ChatClient chatClient;

  public TransactionNode(ChatClient chatClient) {
    this.chatClient = chatClient;
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    // 从State中获取需要翻译的句子
    String sentence = state.value("sentence", "");
    // 把句子交给大模型进行翻译
    PromptTemplate promptTemplate = new PromptTemplate("你是一个英语翻译专家，能 够基于给定的句子进行翻译。" +
      "要求只返回最终翻译的句子，不要返回其他信息。 给定的句子:{sentence}");
    promptTemplate.add("sentence", sentence);
    String result = this.chatClient.prompt().user(promptTemplate.render()).call().content();

    // 将大模型造翻译后的句子存入State
    return Map.of("result", result);
  }
}
