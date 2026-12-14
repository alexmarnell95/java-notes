package features.networking.questions.answers;

/**
 * Q1: TCP, UDP and multicast.
 *
 *                 TCP                         UDP                           Multicast (UDP)
 *   connection    yes (handshake first)       no                            no
 *   delivery      guaranteed (retransmits)    best effort: may be lost      best effort
 *   ordering      guaranteed                  not guaranteed                not guaranteed
 *   boundaries    NO: a continuous byte stream YES: one send = one datagram  yes
 *   receivers     one                         one                           everyone who joined the group
 *   typical use   HTTP, databases, orders     DNS, games, video, metrics    market data, discovery
 *
 * IP address: identifies a machine (interface) on a network. PORT: identifies one application on that
 * machine (0-65535). SOCKET: one endpoint of a conversation, an IP plus a port. A TCP connection is
 * identified by both ends (client ip:port and server ip:port).
 *
 * Trading: market data goes to MANY consumers at once, and only the latest price matters. Multicast
 * sends each packet once, however many listeners there are, and a retransmitted old price is worse
 * than a missed one (gaps are recovered separately). Orders must arrive exactly once and in order, so
 * they use TCP (or a reliable protocol built on UDP).
 *
 * Remember:
 * - TCP = reliable, ordered byte stream, with no message boundaries. UDP = unreliable, unordered
 *   datagrams, but with boundaries.
 * - Port 0 when binding means "pick any free port".
 * - Ports below 1024 usually need admin rights.
 */
public final class Q1 {

    public static void main(String[] args) {
        System.out.println("See the comment above: this question is about definitions.");
    }
}
