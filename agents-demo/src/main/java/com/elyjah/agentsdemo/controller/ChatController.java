package com.elyjah.agentsdemo.controller;


import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.elyjah.agentsdemo.workflow.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class ChatController {

    @Autowired
    private DashScopeChatModel model;

    private final ChainWorkflowService chainWorkflowService;
    private final ParallelWorkflowService parallelWorkflowService;
    private final RoutingWorkflowService routingWorkflowService;
    private final OrchestratorWorkflowService orchestratorWorkflowService;
    private final EvaluatorOptimizerWorkflowService evaluatorOptimizerWorkflowService;
    public ChatController(ChainWorkflowService chainWorkflowService, ParallelWorkflowService parallelWorkflowService, RoutingWorkflowService routingWorkflowService, OrchestratorWorkflowService orchestratorWorkflowService, EvaluatorOptimizerWorkflowService evaluatorOptimizerWorkflowService) {
        this.chainWorkflowService = chainWorkflowService;
        this.parallelWorkflowService = parallelWorkflowService;
        this.routingWorkflowService = routingWorkflowService;
        this.orchestratorWorkflowService = orchestratorWorkflowService;
        this.evaluatorOptimizerWorkflowService = evaluatorOptimizerWorkflowService;
    }


    @RequestMapping("/chat")
    String chat() {
        return ChatClient.builder(model).build().prompt().user("介绍一下你自己").call().content();
    }

    @GetMapping("/chain")
    public String chain(@RequestParam String message) {
        return chainWorkflowService.execute(message);
    }

    @GetMapping("/parallel")
    public String parallel(@RequestParam String message) {
        return parallelWorkflowService.execute(message);
    }

    @GetMapping("/routing")
    public String routing(@RequestParam String message) {
        return routingWorkflowService.execute(message);
    }

    @GetMapping("/orchestrator")
    public String orchestrator(@RequestParam String message) {
        return orchestratorWorkflowService.execute(message);
    }


    @GetMapping("/evaluator")
    public String evaluator(@RequestParam String message) {
        return evaluatorOptimizerWorkflowService.execute(message);
    }


}