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

import java.util.Optional;

public enum EPCISVersion {
    // shall be in ascending order for min/max comparison
    VERSION_1_1_0("1.1.0", "1.1"),
    VERSION_1_2_0("1.2.0", "1.2"),
    VERSION_2_0_0("2.0.0", "2.0"),
    VERSION_2_0_1("2.0.1", "2.0.1"),
    VERSION_2_1_0("2.1.0", "2.1");

  private final String version;

  private final String schemaVersion;

  // current default stays 2.0.1 until 2.1 is released (not ratified as of 01/2027)
  public static final EPCISVersion DEFAULT = VERSION_2_0_1;

  /**
   * Method to return fully-qualified EPCIS Version used in http headers: GS1-EPCIS-Version,
   * GS1-EPCIS-Min, GS1-EPCIS-Max
   *
   * @return fully qualified version ex: 1.1.0, 1.2.0, 2.0.0
   */
  public String getVersion() {
    return this.version;
  }

  /**
   * Method to return schemaVersion string commonly used in EPCIS documents example:
   * "schemaVersion": "2.0"
   *
   * @return compatible schemaVersion ex: 1.1, 1.2, 2.0
   */
  public String getSchemaVersion() {
    return this.schemaVersion;
  }

  EPCISVersion(final String version, final String schemaVersion) {
    this.version = version;
    this.schemaVersion = schemaVersion;
  }

  /**
   * Method to return respective EPCIS version based on provided string input version.
   *
   * @param s input version provided by user ex: 2.0, 1.2, 1.1, 2.0.0, 1.2.0, 1.1.0.
   * @return EPCISVersion returned based on the provided version or schemaVersion string ex:
   *     VERSION_1_1_0, VERSION_1_2_0 or VERSION_2_0_0.
   */
  public static Optional<EPCISVersion> fromString(final String s) {
    for (EPCISVersion v : values()) {
      if (v.version.equals(s) || v.schemaVersion.equals(s)) {
        return Optional.of(v);
      }
    }
    return Optional.empty();
  }

  /**
   * Version as written in the schemaVersion of a document, always MAJOR.MINOR.
   *
   * @return document version ex: 1.2, 2.0 (for 2.0.0 and 2.0.1), 2.1
   */
  public String getDocumentVersion() {
    return this.version.substring(0, this.version.lastIndexOf('.'));
  }

  /**
   * GS1 EPCIS context url for documents of this version: the url without version when this version
   * is the live one ({@link #DEFAULT}), otherwise the url of its newest patch (2.0.0 -> 2.0.1).
   *
   * @return GS1 EPCIS context url for this version
   * @throws UnsupportedOperationException for EPCIS 1.x, which has no JSON-LD context
   */
  public String getJSONContext() {
    return getJSONContext(DEFAULT);
  }

  // live version as parameter, so the tests can check the situation after EPCIS 2.1 is released
  String getJSONContext(final EPCISVersion live) {
    if (compareTo(VERSION_2_0_0) < 0) {
      throw new UnsupportedOperationException("EPCIS " + version + " has no JSON-LD context");
    }
    if (getDocumentVersion().equals(live.getDocumentVersion())) {
      return getDefaultJSONContext();
    }
    return "https://ref.gs1.org/standards/epcis/" + newestPatch().version + "/epcis-context.jsonld";
  }

  // documents only say "2.0", so every 2.0.x version uses the newest 2.0 patch
  private EPCISVersion newestPatch() {
    EPCISVersion newest = this;
    for (final EPCISVersion v : values()) {
      if (v.getDocumentVersion().equals(getDocumentVersion())) {
        newest = v;
      }
    }
    return newest;
  }

  /**
   * Method to get the default GS1 EPCIS context url
   *
   * @return returns the default GS1 EPCIS standard specification url
   */
  public static String getDefaultJSONContext() {
    return "https://ref.gs1.org/standards/epcis/epcis-context.jsonld";
  }
}
