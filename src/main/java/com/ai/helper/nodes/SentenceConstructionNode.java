package com.ai.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

public class SentenceConstructionNode implements NodeAction {
  private final ChatClient chatClient;

  public SentenceConstructionNode(ChatClient chatClient) {
    this.chatClient = chatClient;
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    // 从State中获取需要造句的单词
    String word = state.value("word", "");
    // 把单词交给大模型进行造句
    PromptTemplate promptTemplate = new PromptTemplate("你是一个英语造句专家，能 够基于给定的单词进行造句。" +
      "要求只返回最终造好的句子，不要返回其他信息。 给定的单词:{word}");
    promptTemplate.add("word", word);
    String result = this.chatClient.prompt().user(promptTemplate.render()).call().content();

    // 将大模型造的句子存入State
    return Map.of("sentence", result);
  }
}
