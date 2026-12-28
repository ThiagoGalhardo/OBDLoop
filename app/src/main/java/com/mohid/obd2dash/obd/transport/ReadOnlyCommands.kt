package com.mohid.obd2dash.obd.transport

/** Accept only the canonical ASCII sent by the session. Never trim or split input. */
internal object ReadOnlyCommands {
    private val fixed = setOf(
        "ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATAT1", "ATST19",
        "ATDP", "ATDPN", "ATI", "ATRV",
        "03", "07", "0A", "0902", "0904",
    )
    private val protocol = Regex("ATSP[0-9]")
    // One Mode 01 PID, optionally followed by the ELM single-response hint.
    private val live = Regex("01[0-9A-F]{2}1?")

    fun checkAllowed(command: String) {
        require(command in fixed || protocol.matches(command) || live.matches(command)) {
            "Command blocked in read-only mode"
        }
    }
}
