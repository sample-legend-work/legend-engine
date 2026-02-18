// Copyright 2026 Goldman Sachs
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package org.finos.legend.engine.shared.core.operational.logs;

import org.finos.legend.engine.protocol.pure.m3.SourceInformation;
import org.finos.legend.engine.shared.core.operational.errorManagement.EngineException;
import org.finos.legend.engine.protocol.pure.v1.model.context.EngineErrorType;
import org.junit.Assert;
import org.junit.Test;

public class TestLogInfo
{
    @Test
    public void testConstructorWithEventTypeUserAndMessage()
    {
        LogInfo info = new LogInfo(LoggingEventType.COMPILE_ERROR, "testUser", "compilation failed");
        Assert.assertEquals("testUser", info.user);
        Assert.assertEquals("COMPILE_ERROR", info.eventType);
        Assert.assertEquals("compilation failed", info.message);
        Assert.assertNotNull(info.timeStamp);
    }

    @Test
    public void testConstructorWithEventTypeUserMessageAndDuration()
    {
        LogInfo info = new LogInfo(LoggingEventType.EXECUTE_INTERACTIVE_START, "user1", "started", 1500L);
        Assert.assertEquals("user1", info.user);
        Assert.assertEquals("EXECUTE_INTERACTIVE_START", info.eventType);
        Assert.assertEquals("started", info.message);
        Assert.assertEquals(1500.0, info.duration, 0.001);
    }

    @Test
    public void testConstructorWithUserAndEventType()
    {
        LogInfo info = new LogInfo("user1", LoggingEventType.SERVER_START);
        Assert.assertEquals("user1", info.user);
        Assert.assertEquals("SERVER_START", info.eventType);
    }

    @Test
    public void testConstructorWithUserAndStringEventType()
    {
        LogInfo info = new LogInfo("user1", "CUSTOM_EVENT");
        Assert.assertEquals("user1", info.user);
        Assert.assertEquals("CUSTOM_EVENT", info.eventType);
    }

    @Test
    public void testConstructorWithUserEventTypeAndDuration()
    {
        LogInfo info = new LogInfo("user1", LoggingEventType.GRAPH_START, 250.5);
        Assert.assertEquals("user1", info.user);
        Assert.assertEquals(250.5, info.duration, 0.001);
    }

    @Test
    public void testConstructorWithUserStringEventTypeAndDuration()
    {
        LogInfo info = new LogInfo("user1", "MY_EVENT", 100.0);
        Assert.assertEquals("MY_EVENT", info.eventType);
        Assert.assertEquals(100.0, info.duration, 0.001);
    }

    @Test
    public void testConstructorWithUserEventTypeAndMessage()
    {
        LogInfo info = new LogInfo("user1", LoggingEventType.PARSE_ERROR, "parse failed");
        Assert.assertEquals("parse failed", info.message);
    }

    @Test
    public void testConstructorWithUserStringEventTypeAndMessage()
    {
        LogInfo info = new LogInfo("user1", "EVENT", "msg");
        Assert.assertEquals("msg", info.message);
    }

    @Test
    public void testConstructorWithUserEventTypeAndObject()
    {
        Object obj = new Object();
        LogInfo info = new LogInfo("user1", LoggingEventType.GRAPH_STOP, obj);
        Assert.assertSame(obj, info.info);
    }

    @Test
    public void testConstructorWithUserStringEventTypeAndObject()
    {
        Object obj = "someInfo";
        LogInfo info = new LogInfo("user1", "EVENT", obj);
        Assert.assertSame(obj, info.info);
    }

    @Test
    public void testConstructorWithUserEventTypeObjectAndDuration()
    {
        Object obj = "data";
        LogInfo info = new LogInfo("user1", LoggingEventType.PLAN_GENERATED, obj, 500.0);
        Assert.assertSame(obj, info.info);
        Assert.assertEquals(500.0, info.duration, 0.001);
    }

    @Test
    public void testConstructorWithUserStringEventTypeObjectAndDuration()
    {
        LogInfo info = new LogInfo("user1", "MY_EVENT", "data", 300.0);
        Assert.assertEquals(300.0, info.duration, 0.001);
    }

    @Test
    public void testConstructorWithThrowable()
    {
        RuntimeException ex = new RuntimeException("boom");
        LogInfo info = new LogInfo("user1", LoggingEventType.CATCH_ALL, ex);
        Assert.assertNotNull(info.message);
        Assert.assertNotNull(info.trace);
        Assert.assertTrue(info.trace.contains("RuntimeException"));
    }

    @Test
    public void testConstructorWithStringEventTypeAndThrowable()
    {
        RuntimeException ex = new RuntimeException("err");
        LogInfo info = new LogInfo("user1", "ERROR_EVENT", ex);
        Assert.assertNotNull(info.message);
        Assert.assertNotNull(info.trace);
    }

    @Test
    public void testConstructorWithThrowableAndDuration()
    {
        RuntimeException ex = new RuntimeException("err");
        LogInfo info = new LogInfo("user1", "ERROR_EVENT", ex, 750.0);
        Assert.assertEquals(750.0, info.duration, 0.001);
        Assert.assertNotNull(info.trace);
    }

    @Test
    public void testConstructorWithEngineException()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 5, 1, 5, 10);
        EngineException ex = new EngineException("engine error", sourceInfo, EngineErrorType.PARSER);
        LogInfo info = new LogInfo("user1", LoggingEventType.COMPILE_ERROR, ex);
        Assert.assertEquals("engine error", info.message);
        Assert.assertNotNull(info.sourceInformation);
        Assert.assertEquals("file.pure", info.sourceInformation.sourceId);
    }

    @Test
    public void testConstructorWithWrappedEngineException()
    {
        SourceInformation sourceInfo = new SourceInformation("inner.pure", 3, 1, 3, 10);
        EngineException inner = new EngineException("inner error", sourceInfo, EngineErrorType.COMPILATION);
        RuntimeException wrapper = new RuntimeException("outer", inner);
        LogInfo info = new LogInfo("user1", "EVENT", wrapper);
        Assert.assertEquals("inner error", info.message);
        Assert.assertNotNull(info.sourceInformation);
    }

    @Test
    public void testToStringProducesJson()
    {
        LogInfo info = new LogInfo("user1", LoggingEventType.SERVER_START);
        String json = info.toString();
        Assert.assertNotNull(json);
        Assert.assertTrue(json.contains("\"user\""));
        Assert.assertTrue(json.contains("\"eventType\""));
        Assert.assertTrue(json.contains("user1"));
        Assert.assertTrue(json.contains("SERVER_START"));
    }
}
