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

public class TestEngineException
{
    @Test
    public void testBasicConstructor()
    {
        EngineException ex = new EngineException("test message");
        Assert.assertEquals("test message", ex.getMessage());
        Assert.assertNull(ex.getErrorType());
        Assert.assertEquals(ExceptionCategory.UNKNOWN_ERROR, ex.getErrorCategory());
        Assert.assertEquals(SourceInformation.getUnknownSourceInformation(), ex.getSourceInformation());
    }

    @Test
    public void testConstructorWithCategory()
    {
        EngineException ex = new EngineException("test message", ExceptionCategory.USER_EXECUTION_ERROR);
        Assert.assertEquals("test message", ex.getMessage());
        Assert.assertEquals(ExceptionCategory.USER_EXECUTION_ERROR, ex.getErrorCategory());
    }

    @Test
    public void testConstructorWithCauseEngineException()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 1, 1, 1, 10);
        EngineException cause = new EngineException("cause", sourceInfo, EngineErrorType.PARSER);
        EngineException ex = new EngineException("wrapper", cause);
        Assert.assertEquals("wrapper", ex.getMessage());
        Assert.assertSame(cause, ex.getCause());
        Assert.assertEquals(EngineErrorType.PARSER, ex.getErrorType());
        Assert.assertSame(sourceInfo, ex.getSourceInformation());
    }

    @Test
    public void testConstructorWithCauseNonEngineException()
    {
        RuntimeException cause = new RuntimeException("generic cause");
        EngineException ex = new EngineException("wrapper", cause);
        Assert.assertEquals("wrapper", ex.getMessage());
        Assert.assertSame(cause, ex.getCause());
        Assert.assertNull(ex.getErrorType());
    }

    @Test
    public void testConstructorWithCauseAndCategory()
    {
        RuntimeException cause = new RuntimeException("cause");
        EngineException ex = new EngineException("wrapper", cause, ExceptionCategory.INTERNAL_SERVER_ERROR);
        Assert.assertEquals(ExceptionCategory.INTERNAL_SERVER_ERROR, ex.getErrorCategory());
    }

    @Test
    public void testConstructorWithSourceInfoAndThrowable()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 5, 3, 5, 20);
        RuntimeException cause = new RuntimeException("cause");
        EngineException ex = new EngineException("msg", sourceInfo, cause);
        Assert.assertEquals("msg", ex.getMessage());
        Assert.assertSame(sourceInfo, ex.getSourceInformation());
        Assert.assertSame(cause, ex.getCause());
    }

    @Test
    public void testConstructorWithSourceInfoThrowableAndCategory()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 1, 1, 1, 1);
        RuntimeException cause = new RuntimeException("cause");
        EngineException ex = new EngineException("msg", sourceInfo, cause, ExceptionCategory.SERVER_EXECUTION_ERROR);
        Assert.assertEquals(ExceptionCategory.SERVER_EXECUTION_ERROR, ex.getErrorCategory());
    }

    @Test
    public void testConstructorWithErrorType()
    {
        EngineException ex = new EngineException("parse error", EngineErrorType.PARSER);
        Assert.assertEquals("parse error", ex.getMessage());
        Assert.assertEquals(EngineErrorType.PARSER, ex.getErrorType());
    }

    @Test
    public void testConstructorWithSourceInfoAndErrorType()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 10, 5, 10, 15);
        EngineException ex = new EngineException("compile error", sourceInfo, EngineErrorType.COMPILATION);
        Assert.assertEquals("compile error", ex.getMessage());
        Assert.assertSame(sourceInfo, ex.getSourceInformation());
        Assert.assertEquals(EngineErrorType.COMPILATION, ex.getErrorType());
    }

    @Test
    public void testConstructorWithSourceInfoErrorTypeAndCategory()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 1, 1, 1, 1);
        EngineException ex = new EngineException("msg", sourceInfo, EngineErrorType.COMPOSER, ExceptionCategory.USER_CREDENTIALS_ERROR);
        Assert.assertEquals(EngineErrorType.COMPOSER, ex.getErrorType());
        Assert.assertEquals(ExceptionCategory.USER_CREDENTIALS_ERROR, ex.getErrorCategory());
    }

    @Test
    public void testConstructorWithSourceInfoErrorTypeAndCause()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 1, 1, 1, 1);
        RuntimeException cause = new RuntimeException("root");
        EngineException ex = new EngineException("msg", sourceInfo, EngineErrorType.PARSER, cause);
        Assert.assertEquals(EngineErrorType.PARSER, ex.getErrorType());
        Assert.assertSame(sourceInfo, ex.getSourceInformation());
        Assert.assertSame(cause, ex.getCause());
    }

    @Test
    public void testConstructorWithAllParams()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 1, 1, 1, 1);
        RuntimeException cause = new RuntimeException("root");
        EngineException ex = new EngineException("msg", sourceInfo, EngineErrorType.COMPILATION, cause, ExceptionCategory.INTERNAL_SERVER_ERROR);
        Assert.assertEquals(EngineErrorType.COMPILATION, ex.getErrorType());
        Assert.assertEquals(ExceptionCategory.INTERNAL_SERVER_ERROR, ex.getErrorCategory());
        Assert.assertSame(sourceInfo, ex.getSourceInformation());
        Assert.assertSame(cause, ex.getCause());
    }

    @Test
    public void testFindExceptionPresent()
    {
        EngineException inner = new EngineException("inner");
        RuntimeException middle = new RuntimeException("middle", inner);
        RuntimeException outer = new RuntimeException("outer", middle);
        EngineException found = EngineException.findException(outer);
        Assert.assertSame(inner, found);
    }

    @Test
    public void testFindExceptionDirectMatch()
    {
        EngineException ex = new EngineException("direct");
        Assert.assertSame(ex, EngineException.findException(ex));
    }

    @Test
    public void testFindExceptionNotPresent()
    {
        RuntimeException ex = new RuntimeException("no engine exception", new IllegalArgumentException("arg"));
        Assert.assertNull(EngineException.findException(ex));
    }

    @Test
    public void testFindExceptionNull()
    {
        Assert.assertNull(EngineException.findException(null));
    }

    @Test
    public void testBuildPrettyErrorMessageAllFields()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 10, 5, 10, 15);
        String result = EngineException.buildPrettyErrorMessage("something broke", sourceInfo, EngineErrorType.PARSER);
        Assert.assertEquals("PARSER error at [10:5-15]: something broke", result);
    }

    @Test
    public void testBuildPrettyErrorMessageNoSourceInfo()
    {
        String result = EngineException.buildPrettyErrorMessage("msg", null, EngineErrorType.COMPILATION);
        Assert.assertEquals("COMPILATION error: msg", result);
    }

    @Test
    public void testBuildPrettyErrorMessageNoType()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 1, 1, 1, 1);
        String result = EngineException.buildPrettyErrorMessage("msg", sourceInfo, null);
        Assert.assertEquals(" at [1:1]: msg", result);
    }

    @Test
    public void testBuildPrettyErrorMessageNoMessage()
    {
        String result = EngineException.buildPrettyErrorMessage(null, null, EngineErrorType.PARSER);
        Assert.assertEquals("PARSER error", result);
    }

    @Test
    public void testBuildPrettyErrorMessageUnknownSourceInfo()
    {
        String result = EngineException.buildPrettyErrorMessage("msg", SourceInformation.getUnknownSourceInformation(), EngineErrorType.PARSER);
        Assert.assertEquals("PARSER error: msg", result);
    }

    @Test
    public void testToPretty()
    {
        SourceInformation sourceInfo = new SourceInformation("file.pure", 3, 1, 3, 10);
        EngineException ex = new EngineException("test error", sourceInfo, EngineErrorType.COMPILATION);
        String pretty = ex.toPretty();
        Assert.assertEquals("COMPILATION error at [3:1-10]: test error", pretty);
    }

    @Test
    public void testMayUpdateSourceInformationUpdatesWhenUnknown()
    {
        EngineException ex = new EngineException("msg");
        SourceInformation newSource = new SourceInformation("file.pure", 1, 1, 1, 1);
        ex.mayUpdateSourceInformation(newSource);
        Assert.assertSame(newSource, ex.getSourceInformation());
    }

    @Test
    public void testMayUpdateSourceInformationDoesNotOverwriteExisting()
    {
        SourceInformation original = new SourceInformation("original.pure", 5, 1, 5, 10);
        EngineException ex = new EngineException("msg", original, EngineErrorType.PARSER);
        SourceInformation newSource = new SourceInformation("new.pure", 1, 1, 1, 1);
        ex.mayUpdateSourceInformation(newSource);
        Assert.assertSame(original, ex.getSourceInformation());
    }

    @Test
    public void testMayUpdateSourceInformationUpdatesWhenNull()
    {
        EngineException ex = new EngineException("msg", (SourceInformation) null, (Throwable) null);
        SourceInformation newSource = new SourceInformation("file.pure", 1, 1, 1, 1);
        ex.mayUpdateSourceInformation(newSource);
        Assert.assertSame(newSource, ex.getSourceInformation());
    }

    @Test
    public void testCauseEngineExceptionWithNullSourceInfo()
    {
        EngineException cause = new EngineException("cause", EngineErrorType.COMPILATION);
        EngineException ex = new EngineException("wrapper", cause);
        Assert.assertEquals(EngineErrorType.COMPILATION, ex.getErrorType());
        Assert.assertEquals(SourceInformation.getUnknownSourceInformation(), ex.getSourceInformation());
    }
}
