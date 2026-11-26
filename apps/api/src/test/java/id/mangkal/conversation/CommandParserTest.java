package id.mangkal.conversation;

import static org.assertj.core.api.Assertions.assertThat;

import id.mangkal.report.ReportReason;
import id.mangkal.report.ReportValue;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CommandParserTest {

    private static final UUID ID = UUID.fromString("01936b2e-8c1f-7a3e-9d10-3f2b5c7a9e02");

    @Test
    void parsesReportButton() {
        Command command = CommandParser.button("REPORT:" + ID + ":-1");

        assertThat(command).isEqualTo(new Command.Report(ID, ReportValue.SEPI));
    }

    @Test
    void parsesReasonAndMoreButtons() {
        assertThat(CommandParser.button("REASON:" + ID + ":HUJAN"))
                .isEqualTo(new Command.Reason(ID, ReportReason.HUJAN));
        assertThat(CommandParser.button("REASON:" + ID + ":MORE")).isEqualTo(new Command.MoreReasons(ID));
    }

    @Test
    void buttonIdsRoundTrip() {
        assertThat(CommandParser.button(ButtonIds.report(ID, ReportValue.RAMAI)))
                .isEqualTo(new Command.Report(ID, ReportValue.RAMAI));
    }

    @Test
    void malformedButtonIsUnknown() {
        assertThat(CommandParser.button("REPORT:not-a-uuid:1")).isInstanceOf(Command.Unknown.class);
        assertThat(CommandParser.button("REASON:" + ID + ":NGAWUR")).isInstanceOf(Command.Unknown.class);
    }

    @Test
    void blankTextIsUnknown() {
        InboundMessage message = new InboundMessage(
                ChannelKind.WHATSAPP,
                "+628123",
                "wamid.1",
                InboundType.TEXT,
                "  ",
                null,
                OffsetDateTime.parse("2026-11-25T06:00:00+07:00"));

        assertThat(CommandParser.parse(message)).isInstanceOf(Command.Unknown.class);
    }
}
