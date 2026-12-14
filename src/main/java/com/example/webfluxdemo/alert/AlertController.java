package com.example.webfluxdemo.alert;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.webfluxdemo.model.AcknowledgeRequest;
import com.example.webfluxdemo.model.Alert;
import com.example.webfluxdemo.model.AlertStats;
import com.example.webfluxdemo.model.CreateAlertRequest;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

	private final AlertService alertService;

	public AlertController(AlertService alertService) {
		this.alertService = alertService;
	}

	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Alert> create(@RequestBody CreateAlertRequest request) {
		return alertService.ingestInternal(request);
	}

	@GetMapping
	public Flux<Alert> list() {
		return alertService.findAll();
	}

	@GetMapping("/stats")
	public Mono<AlertStats> stats() {
		return alertService.stats();
	}

	@PostMapping("/{id}/ack")
	public Mono<Alert> acknowledge(@PathVariable String id, @RequestBody AcknowledgeRequest request) {
		return alertService.acknowledge(id, request.operator());
	}

	@PostMapping("/{id}/resolve")
	public Mono<Alert> resolve(@PathVariable String id, @RequestBody AcknowledgeRequest request) {
		return alertService.resolve(id, request.operator());
	}

	@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<Alert> stream() {
		return alertService.streamForOperators();
	}
}
