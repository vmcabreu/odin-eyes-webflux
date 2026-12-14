package com.example.webfluxdemo.alert;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.webfluxdemo.model.Alert;
import com.example.webfluxdemo.model.WebhookAlertRequest;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

	private final AlertService alertService;

	public WebhookController(AlertService alertService) {
		this.alertService = alertService;
	}

	
	@PostMapping("/alerts")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public Mono<Alert> ingest(@RequestBody WebhookAlertRequest request) {
		return alertService.ingestWebhook(request);
	}
}
