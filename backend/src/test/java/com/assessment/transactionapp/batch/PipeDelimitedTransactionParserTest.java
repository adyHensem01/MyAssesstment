package com.assessment.transactionapp.batch;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class PipeDelimitedTransactionParserTest {

    private final PipeDelimitedTransactionParser parser = new PipeDelimitedTransactionParser();

    @Test
    void parsesAWellFormedRowCorrectly() {
        String content = "ACCOUNT_NUMBER|TRX_AMOUNT|DESCRIPTION|TRX_DATE|TRX_TIME|CUSTOMER_ID\n"
                + "8872838283|123.00|FUND TRANSFER|2019-09-12|11:11:11|222\n";

        FileParser.ParseOutcome outcome = parser.parse(toStream(content));

        assertThat(outcome.failures()).isEmpty();
        assertThat(outcome.totalLinesRead()).isEqualTo(1);
        assertThat(outcome.parsed()).hasSize(1);

        ParsedTransaction txn = outcome.parsed().get(0);
        assertThat(txn.getAccountNumber()).isEqualTo("8872838283");
        assertThat(txn.getTrxAmount()).isEqualByComparingTo(new BigDecimal("123.00"));
        assertThat(txn.getDescription()).isEqualTo("FUND TRANSFER");
        assertThat(txn.getTrxDate()).isEqualTo(LocalDate.of(2019, 9, 12));
        assertThat(txn.getTrxTime()).isEqualTo(LocalTime.of(11, 11, 11));
        assertThat(txn.getCustomerId()).isEqualTo("222");
    }

    @Test
    void recordsAMalformedRowAsAFailureWithoutKillingTheBatch() {
        String content = "ACCOUNT_NUMBER|TRX_AMOUNT|DESCRIPTION|TRX_DATE|TRX_TIME|CUSTOMER_ID\n"
                + "8872838283|123.00|FUND TRANSFER|2019-09-12|11:11:11|222\n"   // good row
                + "8872838283|NOT_A_NUMBER|FUND TRANSFER|2019-09-12|11:11:11|222\n" // bad amount
                + "8872838283|123.00|FUND TRANSFER|2019-09-12|11:11:11\n";      // missing field

        FileParser.ParseOutcome outcome = parser.parse(toStream(content));

        assertThat(outcome.totalLinesRead()).isEqualTo(3);
        assertThat(outcome.parsed()).hasSize(1); // only the good row survives
        assertThat(outcome.failures()).hasSize(2);
        assertThat(outcome.failures().get(0).reason()).containsIgnoringCase("not a valid number");
        assertThat(outcome.failures().get(1).reason()).contains("Expected 6 fields");
    }

    @Test
    void skipsTheHeaderRowAndBlankLines() {
        String content = "ACCOUNT_NUMBER|TRX_AMOUNT|DESCRIPTION|TRX_DATE|TRX_TIME|CUSTOMER_ID\n"
                + "\n"
                + "8872838283|123.00|FUND TRANSFER|2019-09-12|11:11:11|222\n";

        FileParser.ParseOutcome outcome = parser.parse(toStream(content));

        assertThat(outcome.parsed()).hasSize(1);
        assertThat(outcome.failures()).isEmpty();
    }

    private InputStream toStream(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }
}
