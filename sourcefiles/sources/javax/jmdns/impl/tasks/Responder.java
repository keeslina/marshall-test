package javax.jmdns.impl.tasks;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.Set;
import java.util.Timer;
import javax.jmdns.impl.DNSIncoming;
import javax.jmdns.impl.DNSOutgoing;
import javax.jmdns.impl.DNSQuestion;
import javax.jmdns.impl.DNSRecord;
import javax.jmdns.impl.JmDNSImpl;
import javax.jmdns.impl.constants.DNSConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Responder extends DNSTask {
    static Logger logger = LoggerFactory.getLogger(Responder.class.getName());
    private final InetAddress _addr;
    private final DNSIncoming _in;
    private final int _port;
    private final boolean _unicast;

    public Responder(JmDNSImpl jmDNSImpl, DNSIncoming in, InetAddress addr, int port) {
        super(jmDNSImpl);
        this._in = in;
        this._addr = addr;
        this._port = port;
        this._unicast = port != DNSConstants.MDNS_PORT;
    }

    public String getName() {
        return "Responder(" + (getDns() != null ? getDns().getName() : "") + ")";
    }

    public String toString() {
        return super.toString() + " incomming: " + this._in;
    }

    public void start(Timer timer) {
        boolean iAmTheOnlyOne = true;
        for (DNSQuestion question : this._in.getQuestions()) {
            logger.trace("{}.start() question={}", (Object) getName(), (Object) question);
            iAmTheOnlyOne = question.iAmTheOnlyOne(getDns());
            if (!iAmTheOnlyOne) {
                break;
            }
        }
        int delay = (!iAmTheOnlyOne || this._in.isTruncated()) ? (JmDNSImpl.getRandom().nextInt(96) + 20) - this._in.elapseSinceArrival() : 0;
        if (delay < 0) {
            delay = 0;
        }
        logger.trace("{}.start() Responder chosen delay={}", (Object) getName(), (Object) Integer.valueOf(delay));
        if (!getDns().isCanceling() && !getDns().isCanceled()) {
            timer.schedule(this, (long) delay);
        }
    }

    public void run() {
        getDns().respondToQuery(this._in);
        Set<DNSQuestion> questions = new HashSet<>();
        Set<DNSRecord> answers = new HashSet<>();
        if (getDns().isAnnounced()) {
            try {
                for (DNSQuestion question : this._in.getQuestions()) {
                    logger.debug("{}.run() JmDNS responding to: {}", (Object) getName(), (Object) question);
                    if (this._unicast) {
                        questions.add(question);
                    }
                    question.addAnswers(getDns(), answers);
                }
                long now = System.currentTimeMillis();
                for (DNSRecord knownAnswer : this._in.getAnswers()) {
                    if (knownAnswer.isStale(now)) {
                        answers.remove(knownAnswer);
                        logger.debug("{} - JmDNS Responder Known Answer Removed", (Object) getName());
                    }
                }
                if (!answers.isEmpty()) {
                    logger.debug("{}.run() JmDNS responding", (Object) getName());
                    DNSOutgoing out = new DNSOutgoing(33792, !this._unicast, this._in.getSenderUDPPayload());
                    if (this._unicast) {
                        out.setDestination(new InetSocketAddress(this._addr, this._port));
                    }
                    out.setId(this._in.getId());
                    for (DNSQuestion question2 : questions) {
                        if (question2 != null) {
                            out = addQuestion(out, question2);
                        }
                    }
                    for (DNSRecord answer : answers) {
                        if (answer != null) {
                            out = addAnswer(out, this._in, answer);
                        }
                    }
                    if (!out.isEmpty()) {
                        getDns().send(out);
                    }
                }
            } catch (Throwable e) {
                logger.warn(getName() + "run() exception ", e);
                getDns().close();
            }
        }
    }
}
