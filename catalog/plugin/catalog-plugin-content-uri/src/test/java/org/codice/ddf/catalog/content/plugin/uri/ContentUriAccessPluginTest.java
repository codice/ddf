/**
 * Copyright (c) Codice Foundation
 *
 * <p>This is free software: you can redistribute it and/or modify it under the terms of the GNU
 * Lesser General Public License as published by the Free Software Foundation, either version 3 of
 * the License, or any later version.
 *
 * <p>This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details. A copy of the GNU Lesser General Public
 * License is distributed along with this program and can be found at
 * <http://www.gnu.org/licenses/lgpl.html>.
 */
package org.codice.ddf.catalog.content.plugin.uri;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ddf.catalog.content.data.ContentItem;
import ddf.catalog.data.Metacard;
import ddf.catalog.data.impl.AttributeImpl;
import ddf.catalog.data.impl.MetacardImpl;
import ddf.catalog.operation.CreateRequest;
import ddf.catalog.operation.UpdateRequest;
import ddf.catalog.plugin.StopProcessingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.HashMap;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

public class ContentUriAccessPluginTest {

  public static final String ID_OR_URI = "ID_OR_URI";

  public static final String CONTENT_URI = "content:abc123";

  private UpdateRequest input;

  private Metacard updateCard;

  private HashMap<String, Metacard> existingMetacards;

  private Metacard existingMetacard;

  private ContentUriAccessPlugin contentUriAccessPlugin;

  @Before
  public void setup() {
    input = mock(UpdateRequest.class);
    updateCard = mock(Metacard.class);
    when(input.getUpdates())
        .thenReturn(Collections.singletonList(new HashMap.SimpleEntry<>(ID_OR_URI, updateCard)));
    existingMetacards = new HashMap<>();
    existingMetacard = mock(Metacard.class);
    existingMetacards.put(ID_OR_URI, existingMetacard);
    contentUriAccessPlugin = new ContentUriAccessPlugin();
  }

  @Test
  public void processPreCreateTrimsResourceUri() throws StopProcessingException {
    MetacardImpl metacard = new MetacardImpl();
    metacard.setAttribute(new AttributeImpl(Metacard.RESOURCE_URI, "  " + CONTENT_URI + "  "));

    CreateRequest createRequest = mock(CreateRequest.class);
    when(createRequest.getMetacards()).thenReturn(Collections.singletonList(metacard));

    assertThat(contentUriAccessPlugin.processPreCreate(createRequest), is(createRequest));
    assertThat(metacard.getAttribute(Metacard.RESOURCE_URI).getValue(), is(equalTo(CONTENT_URI)));
  }

  @Test(expected = StopProcessingException.class)
  public void processPreCreateInvalidResourceUri() throws StopProcessingException {
    MetacardImpl metacard = new MetacardImpl();
    metacard.setAttribute(new AttributeImpl(Metacard.RESOURCE_URI, "https://invalid uri"));

    CreateRequest createRequest = mock(CreateRequest.class);
    when(createRequest.getMetacards()).thenReturn(Collections.singletonList(metacard));

    contentUriAccessPlugin.processPreCreate(createRequest);
  }

  @Test
  public void processPreUpdateTrimsResourceUriBeforeComparing()
      throws StopProcessingException, URISyntaxException {
    MetacardImpl updatedMetacard = new MetacardImpl();
    updatedMetacard.setAttribute(
        new AttributeImpl(Metacard.RESOURCE_URI, "  " + CONTENT_URI + "  "));
    when(input.getUpdates())
        .thenReturn(
            Collections.singletonList(new HashMap.SimpleEntry<>(ID_OR_URI, updatedMetacard)));
    when(existingMetacard.getResourceURI()).thenReturn(new URI(CONTENT_URI));

    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);

    assertThat(
        updatedMetacard.getAttribute(Metacard.RESOURCE_URI).getValue(), is(equalTo(CONTENT_URI)));
  }

  @Test
  public void bothUrisAreContentAndEqual() throws StopProcessingException, URISyntaxException {
    when(updateCard.getResourceURI()).thenReturn(new URI(CONTENT_URI));
    when(existingMetacard.getResourceURI()).thenReturn(new URI(CONTENT_URI));
    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);
    assertNoChanges();
  }

  @Test
  public void bothUrisNull() throws StopProcessingException {
    when(updateCard.getResourceURI()).thenReturn(null);
    when(existingMetacard.getResourceURI()).thenReturn(null);
    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);
    assertNoChanges();
  }

  @Test(expected = StopProcessingException.class)
  public void updateUriNull() throws StopProcessingException, URISyntaxException {
    when(updateCard.getResourceURI()).thenReturn(null);
    when(existingMetacard.getResourceURI()).thenReturn(new URI(CONTENT_URI));
    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);
  }

  @Test(expected = StopProcessingException.class)
  public void existingUriNull() throws StopProcessingException, URISyntaxException {
    when(updateCard.getResourceURI()).thenReturn(new URI(CONTENT_URI));
    when(existingMetacard.getResourceURI()).thenReturn(null);
    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);
  }

  @Test
  public void existingUriNonContent() throws StopProcessingException, URISyntaxException {
    when(updateCard.getResourceURI()).thenReturn(new URI(CONTENT_URI));
    when(existingMetacard.getResourceURI()).thenReturn(new URI("blah:abc123"));
    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);
    assertNoChanges();
  }

  @Test(expected = StopProcessingException.class)
  public void existingUriContent() throws StopProcessingException, URISyntaxException {
    when(updateCard.getResourceURI()).thenReturn(new URI(""));
    when(existingMetacard.getResourceURI())
        .thenReturn(new URI(ContentItem.CONTENT_SCHEME, UUID.randomUUID().toString(), null));
    contentUriAccessPlugin.processPreUpdate(input, existingMetacards);
  }

  private void assertNoChanges() {
    assertThat("Input should not have been modified", input, is(equalTo(input)));
    assertThat(
        "Existing metacards should not have been modified",
        existingMetacards,
        is(equalTo(existingMetacards)));
  }
}
