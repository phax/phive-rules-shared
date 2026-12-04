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

import java.time.ZoneId;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.diver.api.coord.DVRCoordinate;
import com.helger.io.resource.IReadableResource;
import com.helger.phive.api.executorset.IValidationExecutorSet;
import com.helger.phive.api.executorset.IValidationExecutorSetRegistry;
import com.helger.phive.api.source.IValidationSource;
import com.helger.phive.xml.schematron.SchematronNamespaceBeautifier;
import com.helger.phive.xml.schematron.ValidationExecutorSchematron;
import com.helger.phive.xml.schematron.ValidationExecutorSchematronBuilder;
import com.helger.schematron.api.xslt.processor.ISchematronXsltProcessor;
import com.helger.xml.namespace.IIterableNamespaceContext;

/**
 * Utility class for phive-rules libs.
 *
 * @author Philip Helger
 */
@Immutable
public final class PhiveRulesHelper
{
  private PhiveRulesHelper ()
  {}

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT (@NonNull final IReadableResource aRes,
                                                         @Nullable final IIterableNamespaceContext aNsCtx)
  {
    return createXslt2 (aRes, aNsCtx, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 1.0 Schematron.
   *
   * @param aRes
   *        The XSLT resource. May not be <code>null</code>.
   * @param aNsCtx
   *        The namespace context to use. May be <code>null</code>.
   * @param aXsltProcessor
   *        The XSLT processor to use. May be <code>null</code> to use the phive default (Saxon).
   * @param aTimeZone
   *        The time zone of the current date and time during validation. May be <code>null</code>
   *        to use the system default.
   * @return The created executor. Never <code>null</code>.
   * @since 2.0.0
   */
  @NonNull
  public static ValidationExecutorSchematron createXslt1 (@NonNull final IReadableResource aRes,
                                                          @Nullable final IIterableNamespaceContext aNsCtx,
                                                          @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                          @Nullable final ZoneId aTimeZone)
  {
    SchematronNamespaceBeautifier.addMappings (aNsCtx);
    return ValidationExecutorSchematronBuilder.xslt1 (aRes)
                                              .namespaceContext (aNsCtx)
                                              .xsltProcessor (aXsltProcessor)
                                              .timeZone (aTimeZone)
                                              .build ();
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron.
   *
   * @param aRes
   *        The XSLT resource. May not be <code>null</code>.
   * @param aNsCtx
   *        The namespace context to use. May be <code>null</code>.
   * @param aXsltProcessor
   *        The XSLT processor to use. May be <code>null</code> to use the phive default (Saxon).
   * @param aTimeZone
   *        The time zone of the current date and time during validation. May be <code>null</code>
   *        to use the system default.
   * @return The created executor. Never <code>null</code>.
   * @since 2.0.0
   */
  @NonNull
  public static ValidationExecutorSchematron createXslt2 (@NonNull final IReadableResource aRes,
                                                          @Nullable final IIterableNamespaceContext aNsCtx,
                                                          @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                          @Nullable final ZoneId aTimeZone)
  {
    SchematronNamespaceBeautifier.addMappings (aNsCtx);
    return ValidationExecutorSchematronBuilder.xslt2 (aRes)
                                              .namespaceContext (aNsCtx)
                                              .xsltProcessor (aXsltProcessor)
                                              .timeZone (aTimeZone)
                                              .build ();
  }

  /**
   * Create a validation executor for a prebuilt XSLT 3.0 Schematron.
   *
   * @param aRes
   *        The XSLT resource. May not be <code>null</code>.
   * @param aNsCtx
   *        The namespace context to use. May be <code>null</code>.
   * @param aXsltProcessor
   *        The XSLT processor to use. May be <code>null</code> to use the phive default (Saxon).
   * @param aTimeZone
   *        The time zone of the current date and time during validation. May be <code>null</code>
   *        to use the system default.
   * @return The created executor. Never <code>null</code>.
   * @since 2.0.0
   */
  @NonNull
  public static ValidationExecutorSchematron createXslt3 (@NonNull final IReadableResource aRes,
                                                          @Nullable final IIterableNamespaceContext aNsCtx,
                                                          @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                          @Nullable final ZoneId aTimeZone)
  {
    SchematronNamespaceBeautifier.addMappings (aNsCtx);
    return ValidationExecutorSchematronBuilder.xslt3 (aRes)
                                              .namespaceContext (aNsCtx)
                                              .xsltProcessor (aXsltProcessor)
                                              .timeZone (aTimeZone)
                                              .build ();
  }

  @NonNull
  public static <T extends IValidationSource> IValidationExecutorSet <T> requireVESID (@NonNull final IValidationExecutorSetRegistry <T> aRegistry,
                                                                                       @NonNull final DVRCoordinate aCoord)
  {
    final var ret = aRegistry.getOfID (aCoord);
    if (ret == null)
      throw new PhiveRulesInitializationException (aCoord);
    return ret;
  }
}
