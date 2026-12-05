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
import com.helger.cii.d16b.CIID16BNamespaceContext;
import com.helger.cii.d22b.CIID22BNamespaceContext;
import com.helger.io.resource.IReadableResource;
import com.helger.phive.xml.schematron.ValidationExecutorSchematron;
import com.helger.schematron.api.xslt.processor.ISchematronXsltProcessor;

/**
 * Utility class around CII for phive-rules libs.
 *
 * @author Philip Helger
 */
@Immutable
public final class PhiveRulesCIIHelper
{
  private PhiveRulesCIIHelper ()
  {}

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_CII_D16B (@NonNull final IReadableResource aRes)
  {
    return createXslt2CiiD16B (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link CIID16BNamespaceContext}.
   *
   * @param aRes
   *        The XSLT resource. May not be <code>null</code>.
   * @param aXsltProcessor
   *        The XSLT processor to use. May be <code>null</code> to use the phive default (Saxon).
   * @param aTimeZone
   *        The time zone of the current date and time during validation. May be <code>null</code>
   *        to use the system default.
   * @return The created executor. Never <code>null</code>.
   * @since 2.0.0
   */
  @NonNull
  public static ValidationExecutorSchematron createXslt2CiiD16B (@NonNull final IReadableResource aRes,
                                                                 @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                                 @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, CIID16BNamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_CII_D22B (@NonNull final IReadableResource aRes)
  {
    return createXslt2CiiD22B (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link CIID22BNamespaceContext}.
   *
   * @param aRes
   *        The XSLT resource. May not be <code>null</code>.
   * @param aXsltProcessor
   *        The XSLT processor to use. May be <code>null</code> to use the phive default (Saxon).
   * @param aTimeZone
   *        The time zone of the current date and time during validation. May be <code>null</code>
   *        to use the system default.
   * @return The created executor. Never <code>null</code>.
   * @since 2.0.0
   */
  @NonNull
  public static ValidationExecutorSchematron createXslt2CiiD22B (@NonNull final IReadableResource aRes,
                                                                 @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                                 @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, CIID22BNamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }
}
