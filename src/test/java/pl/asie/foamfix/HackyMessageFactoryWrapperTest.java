package pl.asie.foamfix;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.MessageFactory;
import org.junit.Before;
import org.junit.Test;

public class HackyMessageFactoryWrapperTest {

    private MessageFactory delegate;
    private Message expected;
    private HackyMessageFactoryWrapper wrapper;

    @Before
    public void setUp() {
        delegate = mock(MessageFactory.class);
        expected = mock(Message.class);
        wrapper = new HackyMessageFactoryWrapper(delegate);
    }

    @Test
    public void objectMessagesHaveLog4jLookupMarkersNeutralized() {
        when(delegate.newMessage(any(Object.class))).thenReturn(expected);

        Message result = wrapper.newMessage((Object) "hello ${jndi:ldap://example.invalid/a}");

        assertSame(expected, result);
        verify(delegate).newMessage((Object) "hello {jndi:ldap://example.invalid/a}");
    }

    @Test
    public void stringMessagesHaveLog4jLookupMarkersNeutralized() {
        when(delegate.newMessage(any(String.class))).thenReturn(expected);

        Message result = wrapper.newMessage("hello ${jndi:ldap://example.invalid/a}");

        assertSame(expected, result);
        verify(delegate).newMessage("hello {jndi:ldap://example.invalid/a}");
    }

    @Test
    public void stringParamsHaveLookupMarkersNeutralized() {
        when(delegate.newMessage(any(String.class), any(Object[].class))).thenReturn(expected);

        Message result = wrapper.newMessage("pattern ${a} %s %d", "value ${b}", 42);

        assertSame(expected, result);
        verify(delegate).newMessage("pattern {a} %s %d", "value {b}", 42);
    }

    @Test
    public void nullMessageIsPassedThrough() {
        when(delegate.newMessage((String) null)).thenReturn(expected);

        assertSame(expected, wrapper.newMessage((String) null));
        verify(delegate).newMessage((String) null);
    }
}
