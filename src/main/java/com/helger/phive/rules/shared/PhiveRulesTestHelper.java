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

import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.io.resource.IReadableResource;
import com.helger.phive.api.EValidationType;
import com.helger.phive.api.IValidationType;
import com.helger.phive.api.artefact.IValidationArtefact;
import com.helger.phive.api.executor.IValidationExecutor;
import com.helger.phive.xml.schematron.ValidationExecutorSchematron;
import com.helger.phive.xml.source.IValidationSourceXML;
import com.helger.schematron.api.xslt.processor.ISchematronXsltProcessor;
import com.helger.schematron.pure.SchematronResourcePureXPath;
import com.helger.schematron.purexslt.SchematronResourcePureXslt;
import com.helger.schematron.saxon.SaxonXsltProcessor;
import com.helger.schematron.sch.SchematronResourceSCH;
import com.helger.schematron.schxslt.xslt1.SchematronResourceSchXslt_XSLT1;
import com.helger.schematron.schxslt.xslt2.SchematronResourceSchXslt_XSLT2;
import com.helger.schematron.schxslt2.xslt.SchematronResourceSchXslt2;
import com.helger.schematron.xslt.SchematronResourceXSLT;
import com.helger.xml.schema.XMLSchemaCache;

@Immutable
public final class PhiveRulesTestHelper
{
  private static final Logger LOGGER = LoggerFactory.getLogger (PhiveRulesTestHelper.class);

  private PhiveRulesTestHelper ()
  {}

  public static boolean isContentCorrect (@NonNull final IValidationExecutor <IValidationSourceXML> aVE)
  {
    final IValidationArtefact aVA = aVE.getValidationArtefact ();
    final IReadableResource aRes = aVA.getRuleResource ();
    final IValidationType aVT = aVA.getValidationType ();

    if (aVT == EValidationType.XSD)
    {
      // Don't check XSD, because the dependency list will is not correctly
      // available
      // TODO try to parse as XML at least?
      if (false)
      {
        return XMLSchemaCache.getInstance ().getSchema (aRes) != null;
      }
      return true;
    }

    // Use the same settings as the executor, so that the Schematron is checked the way it is
    // executed. The time zone is not needed, because it only affects the validation.
    String sPhase = null;
    Map <String, String> aParameters = null;
    ISchematronXsltProcessor aXsltProcessor = null;
    if (aVE instanceof final ValidationExecutorSchematron aVESch)
    {
      sPhase = aVESch.getPhase ();
      aParameters = aVESch.getAllParameters ();
      aXsltProcessor = aVESch.getXsltProcessor ();
    }
    if (aXsltProcessor == null)
    {
      // Same default as ValidationExecutorSchematron.DEFAULT_XSLT_PROCESSOR_ID. It must be set
      // explicitly, because phive has both Saxon and phoxtrot on the class path
      aXsltProcessor = new SaxonXsltProcessor ();
    }

    // Check that the passed Schematron is valid
    return switch (aVT)
    {
      case EValidationType.SCHEMATRON_PURE_XPATH2 -> SchematronResourcePureXPath.builder (aRes)
                                                                                .phase (sPhase)
                                                                                .build ()
                                                                                .isValidSchematron ();
      case EValidationType.SCHEMATRON_PURE_XSLT1, EValidationType.SCHEMATRON_PURE_XSLT2, EValidationType.SCHEMATRON_PURE_XSLT3 -> SchematronResourcePureXslt.builder (aRes)
                                                                                                                                                            .xsltVersion (aVT.getXsltVersion ())
                                                                                                                                                            .phase (sPhase)
                                                                                                                                                            .xsltProcessor (aXsltProcessor)
                                                                                                                                                            .build ()
                                                                                                                                                            .isValidSchematron ();
      case EValidationType.SCHEMATRON_SCH_ISO_XSLT2 -> SchematronResourceSCH.builder (aRes)
                                                                            .phase (sPhase)
                                                                            .parameters (aParameters)
                                                                            .xsltProcessor (aXsltProcessor)
                                                                            .build ()
                                                                            .isValidSchematron ();
      case EValidationType.SCHEMATRON_SCHXSLT1_XSLT1 -> SchematronResourceSchXslt_XSLT1.builder (aRes)
                                                                                       .phase (sPhase)
                                                                                       .parameters (aParameters)
                                                                                       .xsltProcessor (aXsltProcessor)
                                                                                       .build ()
                                                                                       .isValidSchematron ();
      case EValidationType.SCHEMATRON_SCHXSLT1_XSLT2 -> SchematronResourceSchXslt_XSLT2.builder (aRes)
                                                                                       .phase (sPhase)
                                                                                       .parameters (aParameters)
                                                                                       .xsltProcessor (aXsltProcessor)
                                                                                       .build ()
                                                                                       .isValidSchematron ();
      case EValidationType.SCHEMATRON_SCHXSLT2_XSLT3 -> SchematronResourceSchXslt2.builder (aRes)
                                                                                  .phase (sPhase)
                                                                                  .parameters (aParameters)
                                                                                  .xsltProcessor (aXsltProcessor)
                                                                                  .build ()
                                                                                  .isValidSchematron ();
      case EValidationType.SCHEMATRON_XSLT1, EValidationType.SCHEMATRON_XSLT2, EValidationType.SCHEMATRON_XSLT3, EValidationType.SCHEMATRON_OIOUBL -> SchematronResourceXSLT.builder (aRes)
                                                                                                                                                                            .xsltVersion (aVT.getXsltVersion ())
                                                                                                                                                                            .parameters (aParameters)
                                                                                                                                                                            .xsltProcessor (aXsltProcessor)
                                                                                                                                                                            .build ()
                                                                                                                                                                            .isValidSchematron ();
      default ->
      {
        // Assume success
        LOGGER.warn ("Unexpected validation type: " + aVT + " - assuming it is okay");
        yield true;
      }
    };
  }
}
