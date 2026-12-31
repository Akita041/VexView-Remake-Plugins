package lk.vexview.core.protocol.v3;

import java.math.BigDecimal;

public final class NumberCodec {
    private NumberCodec() {
    }

    public static BigDecimal fromFloat(float value) {
        return new BigDecimal(Float.toString(value));
    }
}
