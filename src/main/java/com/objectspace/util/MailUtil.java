/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MailUtil - Utility for mailing over one or more mail servers configured by
 * Properties file.
 *
 * @author Tim Fitzgerald
 */
public class MailUtil {

    private Session session;
    private String smtpHost;
    private String sender;
    private String mailUser;
    private String mailFrom;
    private String mailFromHost;
    private ArrayList<String> recipientList = new ArrayList<>();

    private static final Map<String, MailUtil> instances = new ConcurrentHashMap<>();

    public static MailUtil get(String name) {
        return instances.computeIfAbsent(name, MailUtil::new);
    }

    public MailUtil(String propsName) {
        try {
            var p = PropUtils.getFromKey(propsName);
            mailUser = PropUtils.getString("mailUser", "", p);
            smtpHost = PropUtils.getString("mailHost", "", p);
            mailFrom = PropUtils.getString("mailFrom", "", p);
            mailFromHost = PropUtils.getString("mailFromHost", "", p);
            recipientList = PropUtils.getList("mailTo", null, p);

            var props = new Properties();
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.user", mailUser);
            props.put("mail.host", smtpHost);
            props.put("mail.debug", "true");
            props.put("mail.store.protocol", "pop3");
            props.put("mail.transport.protocol", "smtp");

            session = Session.getInstance(props, null);
        } catch (Exception e) {
            Logger.error("Error initializing MailUtil", e);
        }
    }

    public void sendMail(String subject, String contents) {
        try {
            var message = new MimeMessage(session);
            message.setFrom(new InternetAddress(mailFromHost));
            for (var nextRecipient : recipientList) {
                message.addRecipient(Message.RecipientType.TO,
                        new InternetAddress(nextRecipient));
            }
            message.setSubject(subject + "<" + mailFrom + ">");
            message.setText(contents);

            Transport.send(message);
        } catch (MessagingException e) {
            Logger.error("Failed to send mail", e);
        }
    }

    public static void main(String[] args) {
        MailUtil.get("SYSLOG").sendMail("this", "that");
    }
}
