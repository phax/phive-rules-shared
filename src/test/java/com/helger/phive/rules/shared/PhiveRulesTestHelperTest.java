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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.jspecify.annotations.NonNull;
import org.junit.Test;

import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.diver.api.coord.DVRCoordinate;
import com.helger.io.resource.ClassPathResource;
import com.helger.io.resource.IReadableResource;
import com.helger.io.resource.inmemory.ReadableResourceString;
import com.helger.phive.api.executorset.ValidationExecutorSetRegistry;
import com.helger.phive.api.mock.PhiveTestFile;
import com.helger.phive.xml.executorset.VesXmlBuilder;
import com.helger.phive.xml.schematron.ValidationExecutorSchematronBuilder;
import com.helger.phive.xml.source.IValidationSourceXML;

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

  /** Reports a failed assertion if the root element has no child element */
  private static final String XSLT_CHILD_REQUIRED = XSLT_PREFIX +
                                                    "2.0\">\n" +
                                                    "  <xsl:template match=\"/\">\n" +
                                                    "    <svrl:schematron-output>\n" +
                                                    "      <xsl:if test=\"not(/*/*)\">\n" +
                                                    "        <svrl:failed-assert id=\"R1\" flag=\"fatal\" location=\"/\" test=\"/*/*\">\n" +
                                                    "          <svrl:text>A child is required</svrl:text>\n" +
                                                    "        </svrl:failed-assert>\n" +
                                                    "      </xsl:if>\n" +
                                                    "    </svrl:schematron-output>\n" +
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

  @Test
  public void testRegistryChecks ()
  {
    final DVRCoordinate aVESIDOK = DVRHelper.createCoordinate ("com.helger.test", "ok", "1.0.0");
    final DVRCoordinate aVESIDMissing = DVRHelper.createCoordinate ("com.helger.test", "missing", "1.0.0");
    final DVRCoordinate aVESIDUnknown = DVRHelper.createCoordinate ("com.helger.test", "unknown", "1.0.0");

    final ValidationExecutorSetRegistry <IValidationSourceXML> aRegistry = new ValidationExecutorSetRegistry <> ();
    VesXmlBuilder.builder ()
                 .vesID (aVESIDOK)
                 .displayName ("OK")
                 .addSchematron (PhiveRulesHelper.createXslt2 (_res ("child.xslt", XSLT_CHILD_REQUIRED),
                                                               null,
                                                               PhiveRulesXsltProcessor.SAXON,
                                                               null))
                 .registerInto (aRegistry);
    assertEquals (0, PhiveRulesTestHelper.getAllMissingRuleResources (aRegistry).size ());
    assertEquals (0, PhiveRulesTestHelper.getAllIncorrectRuleResources (aRegistry).size ());

    VesXmlBuilder.builder ()
                 .vesID (aVESIDMissing)
                 .displayName ("Missing")
                 .addSchematron (PhiveRulesHelper.createXslt2 (new ClassPathResource ("does-not-exist.xslt"),
                                                               null,
                                                               PhiveRulesXsltProcessor.PHOXTROT,
                                                               null))
                 .registerInto (aRegistry);
    assertEquals (1, PhiveRulesTestHelper.getAllMissingRuleResources (aRegistry).size ());
    assertEquals (1, PhiveRulesTestHelper.getAllIncorrectRuleResources (aRegistry).size ());

    final IReadableResource aWithChild = _res ("with-child.xml", "<root><child /></root>");
    final IReadableResource aWithoutChild = _res ("without-child.xml", "<root />");

    // All as expected
    final ICommonsList <PhiveTestFile> aTestFiles = new CommonsArrayList <> ();
    aTestFiles.add (PhiveTestFile.createGoodCase (aWithChild, aVESIDOK));
    aTestFiles.add (new PhiveTestFile (aWithoutChild, aVESIDOK, Set.of ("R1")));
    final ICommonsList <PhiveTestFile> aCallbacks = new CommonsArrayList <> ();
    assertEquals (0, PhiveRulesTestHelper.getAllTestFileFailures (aRegistry, aTestFiles, aCallbacks::add).size ());
    assertEquals (aTestFiles, aCallbacks);

    // Each of them fails
    aTestFiles.clear ();
    aTestFiles.add (PhiveTestFile.createGoodCase (aWithoutChild, aVESIDOK));
    aTestFiles.add (new PhiveTestFile (aWithChild, aVESIDOK, Set.of ("R1")));
    aTestFiles.add (PhiveTestFile.createGoodCase (aWithChild, aVESIDUnknown));
    assertEquals (3, PhiveRulesTestHelper.getAllTestFileFailures (aRegistry, aTestFiles).size ());
  }
}
