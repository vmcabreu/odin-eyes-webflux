package com.example.webfluxdemo.ops;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ops")
public class OperatorHistoryController {

	private final OperatorActionLog actionLog;

	public OperatorHistoryController(OperatorActionLog actionLog) {
		this.actionLog = actionLog;
	}

	@GetMapping("/history")
	public Mono<List<OperatorAction>> history(@RequestParam(required = false) String operator) {
		return Mono.fromCallable(() -> actionLog.byOperator(operator));
	}
}
