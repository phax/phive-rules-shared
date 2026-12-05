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

import javax.xml.XMLConstants;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.io.resource.IReadableResource;
import com.helger.phive.xml.schematron.ValidationExecutorSchematron;
import com.helger.schematron.api.xslt.processor.ISchematronXsltProcessor;
import com.helger.ubl20.UBL20NamespaceContext;
import com.helger.ubl21.UBL21NamespaceContext;
import com.helger.ubl22.UBL22NamespaceContext;
import com.helger.ubl23.UBL23NamespaceContext;
import com.helger.ubl24.UBL24NamespaceContext;
import com.helger.ubl25.UBL25NamespaceContext;
import com.helger.xml.namespace.MapBasedNamespaceContext;

/**
 * Utility class around UBL for phive-rules libs.
 *
 * @author Philip Helger
 */
@Immutable
public final class PhiveRulesUBLHelper
{
  private PhiveRulesUBLHelper ()
  {}

  @NonNull
  @ReturnsMutableObject
  public static MapBasedNamespaceContext createUBL21NSContext (@NonNull final String sNamespaceURI)
  {
    final MapBasedNamespaceContext aNSContext = UBL21NamespaceContext.getInstance ().getClone ();

    // Add the default mapping for the root namespace
    aNSContext.addMapping (XMLConstants.DEFAULT_NS_PREFIX, sNamespaceURI);
    // For historical reasons, the "ubl" prefix is also mapped to this
    // namespace URI
    aNSContext.addMapping ("ubl", sNamespaceURI);

    return aNSContext;
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_UBL20 (@NonNull final IReadableResource aRes)
  {
    return createXslt2Ubl20 (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link UBL20NamespaceContext}.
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
  public static ValidationExecutorSchematron createXslt2Ubl20 (@NonNull final IReadableResource aRes,
                                                               @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                               @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, UBL20NamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_UBL21 (@NonNull final IReadableResource aRes)
  {
    return createXslt2Ubl21 (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link UBL21NamespaceContext}.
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
  public static ValidationExecutorSchematron createXslt2Ubl21 (@NonNull final IReadableResource aRes,
                                                               @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                               @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, UBL21NamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_UBL22 (@NonNull final IReadableResource aRes)
  {
    return createXslt2Ubl22 (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link UBL22NamespaceContext}.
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
  public static ValidationExecutorSchematron createXslt2Ubl22 (@NonNull final IReadableResource aRes,
                                                               @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                               @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, UBL22NamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_UBL23 (@NonNull final IReadableResource aRes)
  {
    return createXslt2Ubl23 (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link UBL23NamespaceContext}.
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
  public static ValidationExecutorSchematron createXslt2Ubl23 (@NonNull final IReadableResource aRes,
                                                               @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                               @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, UBL23NamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_UBL24 (@NonNull final IReadableResource aRes)
  {
    return createXslt2Ubl24 (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link UBL24NamespaceContext}.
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
  public static ValidationExecutorSchematron createXslt2Ubl24 (@NonNull final IReadableResource aRes,
                                                               @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                               @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, UBL24NamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }

  @NonNull
  @Deprecated (forRemoval = true, since = "2.0.0")
  public static ValidationExecutorSchematron createXSLT_UBL25 (@NonNull final IReadableResource aRes)
  {
    return createXslt2Ubl25 (aRes, null, null);
  }

  /**
   * Create a validation executor for a prebuilt XSLT 2.0 Schematron with the namespace context of
   * {@link UBL25NamespaceContext}.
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
  public static ValidationExecutorSchematron createXslt2Ubl25 (@NonNull final IReadableResource aRes,
                                                               @Nullable final ISchematronXsltProcessor aXsltProcessor,
                                                               @Nullable final ZoneId aTimeZone)
  {
    return PhiveRulesHelper.createXslt2 (aRes, UBL25NamespaceContext.getInstance (), aXsltProcessor, aTimeZone);
  }
}
