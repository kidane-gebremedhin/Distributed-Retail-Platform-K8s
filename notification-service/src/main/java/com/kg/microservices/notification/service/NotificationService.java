package com.kg.microservices.notification.service;

import com.kg.microservices.order.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

  private final JavaMailSender javaMailSender;

  @KafkaListener(topics = "order-placed")
  public void listen(OrderPlacedEvent orderPlacedEvent) {
    String firstName = orderPlacedEvent.getEmail().toString().split("@").length >0 ? orderPlacedEvent.getEmail().toString().split("@")[0] : "";
    MimeMessagePreparator messagePreparator = (mimeMessage) -> {
      MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
      messageHelper.setFrom("noreply@shoping.com");
      messageHelper.setTo(orderPlacedEvent.getEmail().toString());
      messageHelper.setSubject(String.format("Your order with order number: %s is placed successfully.", orderPlacedEvent.getOrderNumber()));
      messageHelper.setText(String.format("""
          Hi %s %s,
          
          Your order with order number %s is placed successfully.
          
          Regards,
          KG Shops
          """, firstName, orderPlacedEvent.getLastName().toString(), orderPlacedEvent.getOrderNumber()));
    };

    try {
      javaMailSender.send(messagePreparator);
      log.info("Order notification email sent");
    } catch (MailException e) {
      log.error("Exception occured when sending email", e);
      throw new RuntimeException("Exception occured when sending email");
    }
  }
}
