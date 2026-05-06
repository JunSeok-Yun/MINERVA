package com.dumva.message.core.email.application;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailSendService {

    private final JavaMailSender mailSender;

    public void sendCandidateCredentials(String email, String name, String candidateNo, String rawPassword) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("[Minerva 시험 시스템] 수험번호 및 임시 비밀번호 안내");

            String htmlContent = """
                    <div style="font-family:'Segoe UI', Arial, sans-serif; background:#f4f5f7; padding:32px;">
                        <div style="max-width:600px; margin:auto; background:#ffffff; border-radius:10px;
                            padding:36px; border:1px solid #e3e6ea;">

                            <!-- HEADER -->
                            <div style="text-align:center; margin-bottom:25px;">
                                <div style="font-size:26px; font-weight:700; color:#0d1b3d; letter-spacing:1px;">
                                    MINERVA
                                </div>
                                <div style="font-size:13px; color:#6c7a93; margin-top:4px;">
                                    Intelligence • Precision • Reliability
                                </div>
                            </div>

                            <hr style="border:0; height:1px; background:#d7dbe2; margin:28px 0;" />

                            <!-- BODY -->
                            <h2 style="color:#1f2d3d; font-size:20px; font-weight:600; margin-bottom:20px;">
                                시험 시스템 안내
                            </h2>

                            <p style="font-size:15px; color:#344054; line-height:1.6; margin:0 0 20px 0;">
                                안녕하세요, <strong>%s</strong> 님.<br/>
                                아래는 귀하의 <strong>수험번호</strong>와 <strong>비밀번호</strong>입니다.
                            </p>

                            <div style="background:#eef2fb; padding:18px 22px; 
                                border-left:4px solid #2a4fbf; border-radius:6px; margin:26px 0;">
                                <p style="margin:6px 0; font-size:15px; color:#1b253a;">
                                    <strong>수험번호:</strong> %s
                                </p>
                                <p style="margin:6px 0; font-size:15px; color:#1b253a;">
                                    <strong>비밀번호:</strong> %s
                                </p>
                            </div>
 

                            <hr style="border:0; height:1px; background:#d7dbe2; margin:32px 0;" />

                            <!-- FOOTER -->
                            <div style="text-align:center;">
                                <p style="font-size:13px; color:#8a96a8; margin:4px 0;">
                                    본 메일은 Minerva 팀에서 자동 발송되었습니다.
                                </p>
                                <p style="font-size:12px; color:#b0b7c4; margin-top:2px;">
                                    © 2025 Minerva Team. All rights reserved.
                                </p>
                            </div>
                        </div>
                    </div>
                    """.formatted(name, candidateNo, rawPassword);

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("메일 전송 중 오류 발생", e);
        }
    }
}

