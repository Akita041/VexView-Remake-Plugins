package lk.vexview.core.protocol.v3.negotiation;

/**
 * Opaque negotiated protocol capabilities. The individual capabilities are only ever
 * used as a whole set ({@code EnumSet.allOf(Capability.class)}) during the V3 handshake
 * and carry no externally documented meaning; their names are serialized via {@link #name()}
 * and parsed back via {@link #valueOf(String)}.
 */
public enum Capability {
    CAP_1,
    CAP_2,
    CAP_3,
    CAP_4,
    CAP_5,
    CAP_6,
    CAP_7,
    CAP_8,
    CAP_9,
    CAP_10,
    CAP_11,
    CAP_12,
    CAP_13,
    CAP_14,
    CAP_15
}
