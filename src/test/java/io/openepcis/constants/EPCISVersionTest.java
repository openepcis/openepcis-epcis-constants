/*
 * Copyright 2022-2026 benelog GmbH & Co. KG
 *
 *     Licensed under the Apache License, Version 2.0 (the "License");
 *     you may not use this file except in compliance with the License.
 *     You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *     Unless required by applicable law or agreed to in writing, software
 *     distributed under the License is distributed on an "AS IS" BASIS,
 *     WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *     See the License for the specific language governing permissions and
 *     limitations under the License.
 */
package io.openepcis.constants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EPCISVersionTest {

  private static final String LIVE = "https://ref.gs1.org/standards/epcis/epcis-context.jsonld";
  private static final String V_2_0_1 = "https://ref.gs1.org/standards/epcis/2.0.1/epcis-context.jsonld";
  private static final String V_2_1_0 = "https://ref.gs1.org/standards/epcis/2.1.0/epcis-context.jsonld";

  @ParameterizedTest(name = "{0} is written as {1}")
  @CsvSource({
    "VERSION_1_1_0, 1.1",
    "VERSION_1_2_0, 1.2",
    "VERSION_2_0_0, 2.0",
    "VERSION_2_0_1, 2.0",
    "VERSION_2_1_0, 2.1"
  })
  void documentVersionIsMajorMinor(final EPCISVersion version, final String expected) {
    assertEquals(expected, version.getDocumentVersion());
  }

  @Test
  void whileTwoZeroIsLive() {
    final EPCISVersion live = EPCISVersion.VERSION_2_0_1;
    assertEquals(LIVE, EPCISVersion.VERSION_2_0_0.getJSONContext(live));
    assertEquals(LIVE, EPCISVersion.VERSION_2_0_1.getJSONContext(live));
    assertEquals(V_2_1_0, EPCISVersion.VERSION_2_1_0.getJSONContext(live));
  }

  @Test
  void onceTwoOneIsLive() {
    final EPCISVersion live = EPCISVersion.VERSION_2_1_0;
    assertEquals(V_2_0_1, EPCISVersion.VERSION_2_0_0.getJSONContext(live));
    assertEquals(V_2_0_1, EPCISVersion.VERSION_2_0_1.getJSONContext(live));
    assertEquals(LIVE, EPCISVersion.VERSION_2_1_0.getJSONContext(live));
  }

  @Test
  void defaultVersionUsesTheLinkWithoutVersion() {
    assertEquals(LIVE, EPCISVersion.DEFAULT.getJSONContext());
  }

  @Test
  void versionOneHasNoContext() {
    assertThrows(
        UnsupportedOperationException.class, EPCISVersion.VERSION_1_2_0::getJSONContext);
  }
}
