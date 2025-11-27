package com.luxoft.bankapp.service;

import com.luxoft.bankapp.domain.Email;
import com.luxoft.bankapp.utils.Queue;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class EmailService {

    private final Queue queue = new Queue();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public EmailService() {
        executor.submit(this::emailWorker);
    }

    private void emailWorker() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Email email = queue.get();

                if (email == null) {
                    break;
                }

                System.out.println("Sending email to " + email.to() + " for client "
                        + (email.client() != null ? email.client().getName() : null)
                        + " with subject: " + email.subject());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Email worker thread shutting down.");
    }

    public void sendNotificationEmail(Email email) {
        queue.add(email);
    }

    public void close() {
        queue.close();

        executor.shutdownNow();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                System.err.println("Email service did not shut down in 5 seconds.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}