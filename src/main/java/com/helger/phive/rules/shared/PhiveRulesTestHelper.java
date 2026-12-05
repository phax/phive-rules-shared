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

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.string.StringImplode;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.diagnostics.error.IError;
import com.helger.io.resource.IReadableResource;
import com.helger.phive.api.EValidationType;
import com.helger.phive.api.IValidationType;
import com.helger.phive.api.artefact.IValidationArtefact;
import com.helger.phive.api.execute.ValidationContext;
import com.helger.phive.api.execute.ValidationExecutionManager;
import com.helger.phive.api.executor.IValidationExecutor;
import com.helger.phive.api.executorset.IValidationExecutorSet;
import com.helger.phive.api.executorset.IValidationExecutorSetRegistry;
import com.helger.phive.api.mock.PhiveTestFile;
import com.helger.phive.api.result.ValidationResultList;
import com.helger.phive.xml.schematron.ValidationExecutorSchematron;
import com.helger.phive.xml.source.IValidationSourceXML;
import com.helger.phive.xml.source.ValidationSourceXML;
import com.helger.schematron.api.xslt.processor.ISchematronXsltProcessor;
import com.helger.schematron.pure.SchematronResourcePureXPath;
import com.helger.schematron.purexslt.SchematronResourcePureXslt;
import com.helger.schematron.sch.SchematronResourceSCH;
import com.helger.schematron.schxslt.xslt1.SchematronResourceSchXslt_XSLT1;
import com.helger.schematron.schxslt.xslt2.SchematronResourceSchXslt_XSLT2;
import com.helger.schematron.schxslt2.xslt.SchematronResourceSchXslt2;
import com.helger.schematron.xslt.SchematronResourceXSLT;
import com.helger.xml.schema.XMLSchemaCache;

/**
 * Test helpers for the phive-rules modules. They report problems as lists of messages instead of
 * asserting, so that this library does not depend on a test framework.
 *
 * @author Philip Helger
 */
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
      aXsltProcessor = PhiveRulesXsltProcessor.SAXON;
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

  /**
   * Check that the rule resources of all validation executors in the passed registry exist. A
   * validation executor contained in more than one VES is only checked once.
   *
   * @param aRegistry
   *        The registry to check. May not be <code>null</code>.
   * @return A list with one message per missing rule resource. Never <code>null</code> but empty if
   *         all rule resources exist.
   * @since 2.0.0
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <String> getAllMissingRuleResources (@NonNull final IValidationExecutorSetRegistry <IValidationSourceXML> aRegistry)
  {
    final ICommonsList <String> ret = new CommonsArrayList <> ();
    final Set <IValidationExecutor <IValidationSourceXML>> aChecked = Collections.newSetFromMap (new IdentityHashMap <> ());
    for (final IValidationExecutorSet <IValidationSourceXML> aVES : aRegistry.getAll ())
      for (final IValidationExecutor <IValidationSourceXML> aVE : aVES)
        if (aChecked.add (aVE))
        {
          final IReadableResource aRes = aVE.getValidationArtefact ().getRuleResource ();
          if (!aRes.exists ())
            ret.add ("Rule resource of VES '" + aVES.getID ().getAsSingleID () + "' does not exist: " + aRes);
        }
    return ret;
  }

  /**
   * Check that the rule resources of all validation executors in the passed registry are correct,
   * using {@link #isContentCorrect(IValidationExecutor)}. A validation executor contained in more
   * than one VES is only checked once.
   *
   * @param aRegistry
   *        The registry to check. May not be <code>null</code>.
   * @return A list with one message per incorrect rule resource. Never <code>null</code> but empty
   *         if all rule resources are correct.
   * @since 2.0.0
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <String> getAllIncorrectRuleResources (@NonNull final IValidationExecutorSetRegistry <IValidationSourceXML> aRegistry)
  {
    final ICommonsList <String> ret = new CommonsArrayList <> ();
    final Set <IValidationExecutor <IValidationSourceXML>> aChecked = Collections.newSetFromMap (new IdentityHashMap <> ());
    for (final IValidationExecutorSet <IValidationSourceXML> aVES : aRegistry.getAll ())
      for (final IValidationExecutor <IValidationSourceXML> aVE : aVES)
        if (aChecked.add (aVE) && !isContentCorrect (aVE))
          ret.add ("Rule resource of VES '" +
                   aVES.getID ().getAsSingleID () +
                   "' is not valid: " +
                   aVE.getValidationArtefact ().getRuleResourcePath ());
    return ret;
  }

  /**
   * Validate all passed test files against the VES they reference. A good case must not lead to an
   * error, a bad case must lead to at least one error.
   *
   * @param aRegistry
   *        The registry to resolve the VES from. May not be <code>null</code>.
   * @param aTestFiles
   *        The test files to validate. May not be <code>null</code>.
   * @return A list with one message per failed test file. Never <code>null</code> but empty if all
   *         test files behaved as expected.
   * @since 2.0.0
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <String> getAllTestFileFailures (@NonNull final IValidationExecutorSetRegistry <IValidationSourceXML> aRegistry,
                                                              @NonNull final Iterable <? extends PhiveTestFile> aTestFiles)
  {
    return getAllTestFileFailures (aRegistry, aTestFiles, null);
  }

  /**
   * Validate all passed test files against the VES they reference. A good case must not lead to an
   * error, a bad case must lead to at least one error.
   *
   * @param aRegistry
   *        The registry to resolve the VES from. May not be <code>null</code>.
   * @param aTestFiles
   *        The test files to validate. May not be <code>null</code>.
   * @param aAfterEachFile
   *        An optional callback invoked after each validated test file, e.g. to clear caches. May
   *        be <code>null</code>.
   * @return A list with one message per failed test file. Never <code>null</code> but empty if all
   *         test files behaved as expected.
   * @since 2.0.0
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsList <String> getAllTestFileFailures (@NonNull final IValidationExecutorSetRegistry <IValidationSourceXML> aRegistry,
                                                              @NonNull final Iterable <? extends PhiveTestFile> aTestFiles,
                                                              @Nullable final Consumer <? super PhiveTestFile> aAfterEachFile)
  {
    final ICommonsList <String> ret = new CommonsArrayList <> ();
    for (final PhiveTestFile aTestFile : aTestFiles)
    {
      final String sPath = aTestFile.getResource ().getPath ();
      final String sVESID = aTestFile.getVESID ().getAsSingleID ();
      final IValidationExecutorSet <IValidationSourceXML> aVES = aRegistry.getOfID (aTestFile.getVESID ());
      if (aVES == null)
      {
        ret.add ("Test file '" + sPath + "': VES '" + sVESID + "' is not registered");
        continue;
      }

      LOGGER.info ("Validating '" + sPath + "' against " + aVES.size () + " validation layers using '" + sVESID + "'");

      final ValidationResultList aResults = ValidationExecutionManager.executeValidation (aVES,
                                                                                          ValidationSourceXML.create (aTestFile.getResource ()),
                                                                                          ValidationContext.createDefault (Locale.US));
      if (aTestFile.isGoodCase ())
      {
        if (!aResults.containsNoError ())
          ret.add ("Test file '" +
                   sPath +
                   "' should be valid against '" +
                   sVESID +
                   "', but has " +
                   aResults.getAllCount (IError::isError) +
                   " error(s):\n" +
                   StringImplode.imploder ().source (aResults.getAllErrors ()).separator ('\n').build ());
      }
      else
      {
        if (!aResults.containsAtLeastOneError ())
          ret.add ("Test file '" + sPath + "' should be invalid against '" + sVESID + "', but has no error");
      }

      if (aAfterEachFile != null)
        aAfterEachFile.accept (aTestFile);
    }
    return ret;
  }
}
