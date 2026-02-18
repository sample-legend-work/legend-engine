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

package org.finos.legend.engine.shared.core.operational.errorManagement;

import org.finos.legend.engine.protocol.pure.m3.SourceInformation;
import org.finos.legend.engine.protocol.pure.v1.model.context.EngineErrorType;
import org.junit.Assert;
import org.junit.Test;

public class TestExceptionError
{
    @Test
    public void testDefaultConstructor()
    {
        ExceptionError error = new ExceptionError();
        Assert.assertNull(error.status);
        Assert.assertNull(error.getMessage());
        Assert.assertNull(error.getTrace());
        Assert.assertNull(error.getSourceInformation());
        Assert.assertNull(error.getErrorType());
    }

    @Test
    public void testConstructorWithThrowable()
    {
        RuntimeException cause = new RuntimeException("something went wrong");
        ExceptionError error = new ExceptionError(-1, cause);
        Assert.assertEquals("error", error.status);
        Assert.assertEquals(-1, error.getCode());
        Assert.assertNotNull(error.getMessage());
        Assert.assertNotNull(error.getTrace());
        Assert.assertTrue(error.getTrace().contains("RuntimeException"));
    }

    @Test
    public void testConstructorWithEngineException()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 10, 5, 10, 15);
        EngineException engineEx = new EngineException("compilation failed", sourceInfo, EngineErrorType.COMPILATION);
        ExceptionError error = new ExceptionError(-1, engineEx);

        Assert.assertEquals("error", error.status);
        Assert.assertEquals("compilation failed", error.getMessage());
        Assert.assertEquals(EngineErrorType.COMPILATION, error.getErrorType());
        Assert.assertNotNull(error.getSourceInformation());
        Assert.assertEquals("file.pure", error.getSourceInformation().sourceId);
    }

    @Test
    public void testConstructorWithWrappedEngineException()
    {
        SourceInformation sourceInfo = new SourceInformation("inner.pure", 3, 1, 3, 10);
        EngineException inner = new EngineException("inner error", sourceInfo, EngineErrorType.PARSER);
        RuntimeException outer = new RuntimeException("wrapper", inner);
        ExceptionError error = new ExceptionError(42, outer);

        Assert.assertEquals("error", error.status);
        Assert.assertEquals(42, error.getCode());
        Assert.assertEquals("inner error", error.getMessage());
        Assert.assertEquals(EngineErrorType.PARSER, error.getErrorType());
        Assert.assertNotNull(error.getSourceInformation());
    }

    @Test
    public void testConstructorWithEngineExceptionNoSourceInfo()
    {
        EngineException engineEx = new EngineException("error msg", EngineErrorType.COMPOSER);
        ExceptionError error = new ExceptionError(-1, engineEx);

        Assert.assertEquals("error msg", error.getMessage());
        Assert.assertEquals(EngineErrorType.COMPOSER, error.getErrorType());
        Assert.assertNull(error.getSourceInformation());
    }

    @Test
    public void testTraceContainsStackTrace()
    {
        RuntimeException ex = new RuntimeException("traced error");
        ExceptionError error = new ExceptionError(-1, ex);

        Assert.assertNotNull(error.getTrace());
        Assert.assertTrue(error.getTrace().contains("traced error"));
        Assert.assertTrue(error.getTrace().contains("TestExceptionError"));
    }
}
