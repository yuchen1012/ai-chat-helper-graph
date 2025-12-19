package com.ai.helper.controllers;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/graph")
public class GraphController {
  private final CompiledGraph compiledGraph;

  public GraphController(@Qualifier("loopJokeGraph") CompiledGraph compiledGraph) {
    this.compiledGraph = compiledGraph;
  }

  @GetMapping("/quickStart")
  public String getGraph() {
    Optional<OverAllState> call = compiledGraph.call(Map.of());
    return "ok";
  }

  @GetMapping("/simpleGraph/{word}")
  public Map<String, Object> simpleGraph(@PathVariable("word") String word) {
    Optional<OverAllState> call = compiledGraph.call(Map.of("word", word));
    Map<String, Object> result = call.map(OverAllState::data).orElse(Map.of());
    return result;
  }

  @GetMapping("/joke/{topic}")
  public Map<String, Object> joke(@PathVariable("topic") String topic) {
    Optional<OverAllState> call = compiledGraph.call(Map.of("topic", topic));
    Map<String, Object> result = call.map(OverAllState::data).orElse(Map.of());
    return result;
  }

  @GetMapping("/loop/{topic}")
  public Map<String, Object> loop(@PathVariable("topic") String topic) {
    Optional<OverAllState> call = compiledGraph.call(Map.of("topic", topic));
    Map<String, Object> result = call.map(OverAllState::data).orElse(Map.of());
    return result;
  }
}
