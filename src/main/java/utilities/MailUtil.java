package utilities;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.regex.*;
import jakarta.mail.*;
import jakarta.mail.search.FromStringTerm;
import extensions.Verifications;

// Reads the most recent message from a Gmail inbox over IMAPS, using an app password
// (Google Account > Security > App passwords) rather than the account's real password.
public class MailUtil {

    // Part of the sender address of the sign-in code email.
    public static final String MAIL_SENDER = "heirloom4life.com";

    public static Message getFirstMail() throws MessagingException, IOException {
        // Windows' console codepage isn't UTF-8 by default, so non-ASCII subjects/bodies
        // (Hebrew, emoji, ...) would otherwise print as "?"
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

        String email = DataUtil.resolveEnv("${ACCOUNT_NAME}");
        // Add APP_PASSWORD=<your app password from myaccount.google.com/apppasswords> to .env
        String appPassword = DataUtil.resolveEnv("${APP_PASSWORD}");

        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        Store store = Session.getInstance(props).getStore("imaps");
        store.connect("imap.gmail.com", email, appPassword);

        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);

        Message[] messages = inbox.getMessages();
        Message firstMail = messages[messages.length - 1]; // most recent, same order as the inbox UI

        out.println("From: " + firstMail.getFrom()[0]);
        out.println("Subject: " + firstMail.getSubject());
        out.println("Date: " + firstMail.getSentDate());
        out.println("Body: " + getBody(firstMail));

        inbox.close(false);
        store.close();
        return firstMail;
    }

    // Polls the inbox for the most recent email from senderDomain sent today; fails the test via
    // Verifications.assertFailed if none shows up within secondsTimeout. (IMAP has no equivalent of
    // Gmail's "Primary" UI tab/category, so this searches the whole inbox.)
    public static Message findEmailToday(String senderDomain, int secondsTimeout) throws MessagingException {
        return findEmailSince(senderDomain, LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant(), secondsTimeout);
    }

    // Same, but only counts an email sent at or after "since" (e.g. the moment a code was requested),
    // so an older message from the same sender is never mistaken for the new one.
    public static Message findEmailSince(String senderDomain, Instant since, int secondsTimeout) throws MessagingException {
        String email = DataUtil.resolveEnv("${ACCOUNT_NAME}");
        String appPassword = DataUtil.resolveEnv("${APP_PASSWORD}");

        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        Store store = Session.getInstance(props).getStore("imaps");
        store.connect("imap.gmail.com", email, appPassword);

        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);

        Message found = WaitForElement.waitFor(() -> emailSince(inbox, senderDomain, since), secondsTimeout);

        inbox.close(false);
        store.close();

        if (found == null) {
            Verifications.assertFailed("No email from " + senderDomain + " arrived since " + since);
        }
        return found;
    }

    // Waits for an email from senderDomain sent at or after "since" and returns the 6-digit code in its body
    // (e.g. a sign-in code); fails the test if the email or the code isn't there.
    public static String findCodeSince(String senderDomain, Instant requestedAt, int secondsTimeout) throws MessagingException {
        // A few seconds back covers the small clock difference between this machine and the mail server.
        Instant since = requestedAt.minusSeconds(10);
        Store store = Session.getInstance(new Properties()).getStore("imaps");
        store.connect("imap.gmail.com", DataUtil.resolveEnv("${ACCOUNT_NAME}"), DataUtil.resolveEnv("${APP_PASSWORD}"));
        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);

        String code = null;
        try {
            Message found = WaitForElement.waitFor(() -> emailSince(inbox, senderDomain, since), secondsTimeout);
            if (found != null) {
                Matcher m = Pattern.compile("(?<![#\\w])\\d{6}(?!\\w)").matcher(getBody(found));
                if (m.find()) code = m.group();
            }
        } catch (IOException ignored) {
            // unreadable body: reported below as "no code"
        }
        inbox.close(false);
        store.close();

        if (code == null) {
            Verifications.assertFailed("No 6-digit code from " + senderDomain + " arrived since " + since);
        }
        return code;
    }

    // One poll attempt: the most recent message from senderDomain sent at or after "since", or null if there's none yet.
    private static Message emailSince(Folder inbox, String senderDomain, Instant since) {
        try {
            inbox.getMessageCount(); // refresh the open folder so mail that arrived after it was opened is visible
            Message[] matches = inbox.search(new FromStringTerm(senderDomain));
            Message found = null;
            for (Message m : matches) {
                Date sent = m.getSentDate();
                if (sent == null || sent.toInstant().isBefore(since)) continue;
                if (found == null || sent.after(found.getSentDate())) found = m;
            }
            return found;
        } catch (MessagingException e) {
            return null;
        }
    }

    // The message's text, taking the first "text/plain" part when it's multipart (e.g. has attachments).
    private static String getBody(Message message) throws MessagingException, IOException {
        Object content = message.getContent();
        if (!(content instanceof Multipart)) return String.valueOf(content);

        Multipart multipart = (Multipart) content;
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart part = multipart.getBodyPart(i);
            if (part.isMimeType("text/plain")) return (String) part.getContent();
        }
        return String.valueOf(multipart.getBodyPart(0).getContent());
    }
}
