/*
 * Copyright (C) 2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.phive.rules.shared;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.NonNull;
import org.junit.Test;

import com.helger.io.resource.IReadableResource;
import com.helger.io.resource.inmemory.ReadableResourceString;
import com.helger.phive.xml.schematron.ValidationExecutorSchematronBuilder;

/**
 * Test class for class {@link PhiveRulesTestHelper}.
 *
 * @author Philip Helger
 */
public final class PhiveRulesTestHelperTest
{
  private static final String SCH = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                                    "<schema xmlns=\"http://purl.oclc.org/dsdl/schematron\" queryBinding=\"xslt2\">\n" +
                                    "  <pattern>\n" +
                                    "    <rule context=\"/root\">\n" +
                                    "      <assert test=\"child\" id=\"R1\">A child is required</assert>\n" +
                                    "    </rule>\n" +
                                    "  </pattern>\n" +
                                    "</schema>";

  private static final String XSLT_PREFIX = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                                            "<xsl:stylesheet xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"" +
                                            " xmlns:svrl=\"http://purl.oclc.org/dsdl/svrl\" version=\"";
  private static final String XSLT_SUFFIX = "\">\n" +
                                            "  <xsl:template match=\"/\">\n" +
                                            "    <svrl:schematron-output />\n" +
                                            "  </xsl:template>\n" +
                                            "</xsl:stylesheet>";

  @NonNull
  private static IReadableResource _res (@NonNull final String sID, @NonNull final String sContent)
  {
    return new ReadableResourceString (sID, sContent, StandardCharsets.UTF_8);
  }

  @Test
  public void testSchematron ()
  {
    assertTrue (PhiveRulesTestHelper.isContentCorrect (ValidationExecutorSchematronBuilder.pureXPath2 (_res ("pure.sch",
                                                                                                             SCH))
                                                                                          .build ()));
    assertTrue (PhiveRulesTestHelper.isContentCorrect (ValidationExecutorSchematronBuilder.schIso (_res ("iso.sch",
                                                                                                         SCH))
                                                                                          .build ()));
  }

  @Test
  public void testXSLT ()
  {
    final String sXslt2 = XSLT_PREFIX + "2.0" + XSLT_SUFFIX;
    final String sXslt3 = XSLT_PREFIX + "3.0" + XSLT_SUFFIX;

    assertTrue (PhiveRulesTestHelper.isContentCorrect (ValidationExecutorSchematronBuilder.xslt2 (_res ("v2-as-2.xslt",
                                                                                                        sXslt2))
                                                                                          .build ()));
    assertTrue (PhiveRulesTestHelper.isContentCorrect (PhiveRulesHelper.createXslt2 (_res ("v2-helper.xslt", sXslt2),
                                                                                     null,
                                                                                     null,
                                                                                     null)));
    assertTrue (PhiveRulesTestHelper.isContentCorrect (ValidationExecutorSchematronBuilder.xslt3 (_res ("v3-as-3.xslt",
                                                                                                        sXslt3))
                                                                                          .build ()));

    // A stylesheet declaring XSLT 3.0 must not be used as XSLT 2.0
    assertFalse (PhiveRulesTestHelper.isContentCorrect (ValidationExecutorSchematronBuilder.xslt2 (_res ("v3-as-2.xslt",
                                                                                                         sXslt3))
                                                                                           .build ()));
  }
}
