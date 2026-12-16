
package com.agent.controller;

import com.agent.service.AgentService;

import reactor.core.publisher.Flux;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/ask")
    public String askAI(@RequestBody AgentRequest request) {

        return agentService.askAI(request.question());
    }

    public record AgentRequest(String question) {
    }
}
