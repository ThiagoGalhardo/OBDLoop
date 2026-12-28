package com.mohid.obd2dash.obd

import com.mohid.obd2dash.obd.transport.ReadOnlyCommands
import com.mohid.obd2dash.obd.transport.SimulatedObdTransport
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ReadOnlyCommandsTest {
    @Test
    fun allowsInitializationPollingAndDiagnostics() {
        val allowed = listOf(
            "ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATAT1", "ATST19",
            "ATDPN", "ATDP", "ATI", "ATRV", "0100", "0120", "0101", "0104",
            "010C", "010C1", "03", "07", "0A", "0902", "0904",
        ) + (0..9).map { "ATSP$it" }
        allowed.forEach(ReadOnlyCommands::checkAllowed)
        PidRegistry.all.forEach {
            ReadOnlyCommands.checkAllowed(it.command)
            ReadOnlyCommands.checkAllowed(it.command + "1")
        }
    }

    @Test
    fun simulatorRejectsUnsafeRequestsAndKeepsReading() = runBlocking {
        val sim = SimulatedObdTransport(listOf("P0300"), latencyMs = 0L..0L)
        sim.open()
        try {
            for (command in listOf(
                "", " ", "04", "0400", "0 4", "08", "14FFFFFF", "1003", "1101",
                "2701", "2EF190", "3101", "ATSH7E0", "ATSP10", "ATZ04", "AT",
                "03\r04", "010C\n04", "ATZ\r\n03", "010C;04", "010C04", "0307",
                "010C 04", "010C2", "010c", "01ＦＦ", "03\u0000", "03\r", "03\n",
            )) {
                try {
                    sim.request(command, 500)
                    fail("Accepted unsafe command: $command")
                } catch (_: IllegalArgumentException) {
                    // Rejection must happen before the simulator processes the request.
                }
            }
            val session = ObdSession(sim)
            assertTrue(session.initialize().version.contains("ELM327"))
            val supported = session.scanSupportedPids()
            assertTrue(PidRegistry.RPM.pid in supported)
            assertTrue(session.read(PidRegistry.RPM) is ReadResult.Value)
            assertTrue(session.readMonitorStatus() != null)
            assertTrue(session.readVehicleIdentity(supported).vin != null)
            val stored = session.readTroubleCodes(DiagnosticCode.Kind.STORED)
            assertTrue(stored.single().code == "P0300")
            assertTrue(session.readTroubleCodes(DiagnosticCode.Kind.PENDING).isEmpty())
            assertTrue(session.readTroubleCodes(DiagnosticCode.Kind.PERMANENT).isEmpty())
        } finally {
            sim.close()
        }
    }
}
