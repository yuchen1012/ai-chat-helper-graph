package com.ai.helper.config;

import com.ai.helper.nodes.*;
import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class GraphConfig  {

  @Bean("quickStartGraph")
  public CompiledGraph quickStartGraph() throws GraphStateException {
    KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
      @Override
      public Map<String, KeyStrategy> apply() {
        return Map.of("input1", new ReplaceStrategy(), "input2", new ReplaceStrategy());
      }
    };
    // 定义状态图 StateGraph
    StateGraph quickStartGraph = new StateGraph("quickStartGraph", keyStrategyFactory);

    // 定义节点
    quickStartGraph.addNode("node1", AsyncNodeAction.node_async(new NodeAction() {
      @Override
      public Map<String, Object> apply(OverAllState state) throws Exception {
        return Map.of("input1", 1, "input2", 1);
      }
    }));

    quickStartGraph.addNode("node2", AsyncNodeAction.node_async(new NodeAction() {
      @Override
      public Map<String, Object> apply(OverAllState state) throws Exception {
        return Map.of("input1", 2, "input2", 2);
      }
    }));

    // 定义边
    quickStartGraph.addEdge(StateGraph.START, "node1");
    quickStartGraph.addEdge("node1", "node2");
    quickStartGraph.addEdge("node2", StateGraph.END);

    // 编译状态图
    return quickStartGraph.compile();
  }

  @Bean("simpleGraph")
  public CompiledGraph SimpleNode(ChatClient.Builder builder) throws GraphStateException {
    KeyStrategyFactory keyStrategyFactory = () -> Map.of("word", new ReplaceStrategy(), "sentence", new ReplaceStrategy(), "result", new ReplaceStrategy());
    StateGraph stateGraph = new StateGraph("simple-graph", keyStrategyFactory);
    stateGraph.addNode("SentenceConstructionNode", AsyncNodeAction.node_async(new SentenceConstructionNode(builder.build())));
    stateGraph.addNode("TransactionNode", AsyncNodeAction.node_async(new TransactionNode(builder.build())));

    // 定义边
    stateGraph.addEdge(StateGraph.START, "SentenceConstructionNode");
    stateGraph.addEdge("SentenceConstructionNode", "TransactionNode");
    stateGraph.addEdge("TransactionNode", StateGraph.END);

    return stateGraph.compile();
  }

  @Bean("jokeGraph")
  public CompiledGraph JokeGraph(ChatClient.Builder builder) throws GraphStateException {
    KeyStrategyFactory keyStrategyFactory = () -> Map.of("topic", new ReplaceStrategy(), "joke", new ReplaceStrategy(), "result", new ReplaceStrategy());
    StateGraph stateGraph = new StateGraph("joke-graph", keyStrategyFactory);

    stateGraph.addNode("GenerateJokeNode", AsyncNodeAction.node_async(new GenerateJokeNode(builder.build())));
    stateGraph.addNode("EvaluateJokeNode", AsyncNodeAction.node_async(new EvaluateJokeNode(builder.build())));
    stateGraph.addNode("EnhanceJokeQualityNode", AsyncNodeAction.node_async(new EnhanceJokeQualityNode(builder.build())));

    // 定义边
    stateGraph.addEdge(StateGraph.START, "GenerateJokeNode");
    stateGraph.addEdge("GenerateJokeNode", "EvaluateJokeNode");
    stateGraph.addConditionalEdges("EvaluateJokeNode", AsyncEdgeAction.edge_async(state -> state.value("result", "优秀")), Map.of("优秀", StateGraph.END, "不够优秀", "EnhanceJokeQualityNode"));
    stateGraph.addEdge("EnhanceJokeQualityNode", StateGraph.END);

    return stateGraph.compile();
  }

  @Bean("loopJokeGraph")
  public CompiledGraph loopJokeGraph(ChatClient.Builder builder) throws GraphStateException {
    KeyStrategyFactory keyStrategyFactory = () -> Map.of("topic", new ReplaceStrategy(), "joke", new ReplaceStrategy(), "result", new ReplaceStrategy(), "score", new ReplaceStrategy());
    StateGraph stateGraph = new StateGraph("joke-graph", keyStrategyFactory);

    stateGraph.addNode("GenerateJokeNode", AsyncNodeAction.node_async(new GenerateJokeNode(builder.build())));
    stateGraph.addNode("LoopEvaluateJokeNode", AsyncNodeAction.node_async(new LoopEvaluateJokeNode(builder.build(), 3, 3)));
//    stateGraph.addNode("EnhanceJokeQualityNode", AsyncNodeAction.node_async(new EnhanceJokeQualityNode(builder.build())));

    // 定义边
    stateGraph.addEdge(StateGraph.START, "GenerateJokeNode");
    stateGraph.addEdge("GenerateJokeNode", "LoopEvaluateJokeNode");
    stateGraph.addConditionalEdges("LoopEvaluateJokeNode", AsyncEdgeAction.edge_async(state -> state.value("result", "continue")),
      Map.of("break", StateGraph.END, "continue", "GenerateJokeNode"));
//    stateGraph.addEdge("LoopEvaluateJokeNode", StateGraph.END);

    return stateGraph.compile();
  }
}
