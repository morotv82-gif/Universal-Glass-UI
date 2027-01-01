package com.morotv82.universalglass.compat
import org.junit.Assert.assertEquals
import org.junit.Test
class CapabilityStateTest {
 @Test fun capabilityStatesAreExplicit() {
  assertEquals(3, CapabilityState.entries.size)
  assertEquals(CapabilityState.PERMISSION_REQUIRED, CapabilityState.valueOf("PERMISSION_REQUIRED"))
 }
}
