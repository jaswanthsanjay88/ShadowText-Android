package org.briarproject.shadowtext.blog;

import org.briarproject.bramble.api.FormatException;
import org.briarproject.bramble.api.client.ClientHelper;
import org.briarproject.bramble.api.contact.Contact;
import org.briarproject.bramble.api.data.BdfDictionary;
import org.briarproject.bramble.api.data.BdfEntry;
import org.briarproject.bramble.api.data.BdfList;
import org.briarproject.bramble.api.data.MetadataParser;
import org.briarproject.bramble.api.db.CommitAction;
import org.briarproject.bramble.api.db.DatabaseComponent;
import org.briarproject.bramble.api.db.DbException;
import org.briarproject.bramble.api.db.EventAction;
import org.briarproject.bramble.api.db.Transaction;
import org.briarproject.bramble.api.event.Event;
import org.briarproject.bramble.api.identity.Author;
import org.briarproject.bramble.api.identity.IdentityManager;
import org.briarproject.bramble.api.identity.LocalAuthor;
import org.briarproject.bramble.api.sync.Group;
import org.briarproject.bramble.api.sync.Message;
import org.briarproject.bramble.api.sync.MessageId;
import org.briarproject.bramble.test.BrambleMockTestCase;
import org.briarproject.bramble.test.DbExpectations;
import org.briarproject.shadowtext.api.blog.Blog;
import org.briarproject.shadowtext.api.blog.BlogCommentHeader;
import org.briarproject.shadowtext.api.blog.BlogFactory;
import org.briarproject.shadowtext.api.blog.BlogPostFactory;
import org.briarproject.shadowtext.api.blog.BlogPostHeader;
import org.briarproject.shadowtext.api.blog.event.BlogPostAddedEvent;
import org.briarproject.shadowtext.api.identity.AuthorInfo;
import org.briarproject.shadowtext.api.identity.AuthorManager;
import org.jmock.Expectations;
import org.junit.Test;

import static org.briarproject.bramble.api.sync.validation.IncomingMessageHook.DeliveryAction.ACCEPT_SHARE;
import static org.briarproject.bramble.test.TestUtils.getContact;
import static org.briarproject.bramble.test.TestUtils.getGroup;
import static org.briarproject.bramble.test.TestUtils.getLocalAuthor;
import static org.briarproject.bramble.test.TestUtils.getMessage;
import static org.briarproject.bramble.util.StringUtils.getRandomString;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_AUTHOR;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_COMMENT;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_ORIGINAL_MSG_ID;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_ORIGINAL_PARENT_MSG_ID;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_PARENT_MSG_ID;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_READ;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_TIMESTAMP;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_TIME_RECEIVED;
import static org.briarproject.shadowtext.api.blog.BlogConstants.KEY_TYPE;
import static org.briarproject.shadowtext.api.blog.BlogConstants.MAX_BLOG_COMMENT_TEXT_LENGTH;
import static org.briarproject.shadowtext.api.blog.BlogManager.CLIENT_ID;
import static org.briarproject.shadowtext.api.blog.BlogManager.MAJOR_VERSION;
import static org.briarproject.shadowtext.api.blog.MessageType.COMMENT;
import static org.briarproject.shadowtext.api.blog.MessageType.POST;
import static org.briarproject.shadowtext.api.blog.MessageType.WRAPPED_COMMENT;
import static org.briarproject.shadowtext.api.blog.MessageType.WRAPPED_POST;
import static org.briarproject.shadowtext.api.identity.AuthorInfo.Status.NONE;
import static org.briarproject.shadowtext.api.identity.AuthorInfo.Status.OURSELVES;
import static org.briarproject.shadowtext.api.identity.AuthorInfo.Status.VERIFIED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BlogManagerImplTest extends BrambleMockTestCase {

	private final BlogManagerImpl blogManager;
	private final DatabaseComponent db = context.mock(DatabaseComponent.class);
	private final AuthorManager authorManager =
			context.mock(AuthorManager.class);
	private final IdentityManager identityManager =
			context.mock(IdentityManager.class);
	private final ClientHelper clientHelper = context.mock(ClientHelper.class);
	private final BlogFactory blogFactory = context.mock(BlogFactory.class);
	private final BlogPostFactory blogPostFactory =
			context.mock(BlogPostFactory.class);

	private final LocalAuthor localAuthor1;
	private final AuthorInfo ourselvesInfo = new AuthorInfo(OURSELVES);
	private final AuthorInfo verifiedInfo = new AuthorInfo(VERIFIED);
	private final BdfList authorList1;
	private final Blog blog1, blog2;
	private final Message message;
	private final MessageId messageId;
	private final long timestamp, timeReceived;
	private final String comment;

	public BlogManagerImplTest() {
		MetadataParser metadataParser = context.mock(MetadataParser.class);
		blogManager = new BlogManagerImpl(db, identityManager, authorManager,
				clientHelper, metadataParser, blogFactory, blogPostFactory);

		localAuthor1 = getLocalAuthor();
		authorList1 = authorToBdfList(localAuthor1);
		blog1 = createBlog(localAuthor1);
		blog2 = createBlog(getLocalAuthor());
		message = getMessage(blog1.getId());
		messageId = message.getId();
		timestamp = message.getTimestamp();
		timeReceived = timestamp + 1;
		comment = getRandomString(MAX_BLOG_COMMENT_TEXT_LENGTH);
	}

	@Test
	public void testOpenDatabaseHook() throws DbException {
		Transaction txn = new Transaction(null, false);

		context.checking(new Expectations() {{
			oneOf(identityManager).getLocalAuthor(txn);
			will(returnValue(blog1.getAuthor()));
			oneOf(blogFactory).createBlog(blog1.getAuthor());
			will(returnValue(blog1));
			oneOf(db).addGroup(txn, blog1.getGroup());
		}});

		blogManager.onDatabaseOpened(txn);
		context.assertIsSatisfied();
	}

	@Test
	public void testRemovingContact() throws DbException {
		Transaction txn = new Transaction(null, false);
		Contact contact = getContact(blog2.getAuthor(),
				blog1.getAuthor().getId(), true);

		context.checking(new Expectations() {{
			oneOf(blogFactory).createBlog(blog2.getAuthor());
			will(returnValue(blog2));
			oneOf(db).containsGroup(txn, blog2.getId());
			will(returnValue(true));
			oneOf(identityManager).getLocalAuthor(txn);
			will(returnValue(blog1.getAuthor()));
			oneOf(db).removeGroup(txn, blog2.getGroup());
		}});

		blogManager.removingContact(txn, contact);
		context.assertIsSatisfied();
	}

	@Test
	public void testRemovingContactAfterRemovingBlog() throws DbException {
		Transaction txn = new Transaction(null, false);
		Contact contact = getContact(blog2.getAuthor(),
				blog1.getAuthor().getId(), true);

		context.checking(new Expectations() {{
			oneOf(blogFactory).createBlog(blog2.getAuthor());
			will(returnValue(blog2));
			oneOf(db).containsGroup(txn, blog2.getId());
			will(returnValue(false));
		}});

		blogManager.removingContact(txn, contact);
		context.assertIsSatisfied();
	}

	@Test
	public void testIncomingMessage() throws DbException, FormatException {
		Transaction txn = new Transaction(null, false);
		BdfList body = BdfList.of("body");
		BdfDictionary meta = BdfDictionary.of(
				new BdfEntry(KEY_TYPE, POST.getInt()),
				new BdfEntry(KEY_TIMESTAMP, timestamp),
				new BdfEntry(KEY_TIME_RECEIVED, timeReceived),
				new BdfEntry(KEY_AUTHOR, authorList1),
				new BdfEntry(KEY_READ, false)
		);

		context.checking(new Expectations() {{
			oneOf(clientHelper).parseAndValidateAuthor(authorList1);
			will(returnValue(localAuthor1));
			oneOf(authorManager).getAuthorInfo(txn, localAuthor1.getId());
			will(returnValue(verifiedInfo));
		}});

		assertEquals(ACCEPT_SHARE,
				blogManager.incomingMessage(txn, message, body, meta));
		context.assertIsSatisfied();

		assertEquals(1, txn.getActions().size());
		CommitAction action = txn.getActions().get(0);
		assertTrue(action instanceof EventAction);
		Event event = ((EventAction) action).getEvent();
		assertTrue(event instanceof BlogPostAddedEvent);
		BlogPostAddedEvent e = (BlogPostAddedEvent) event;
		assertEquals(blog1.getId(), e.getGroupId());

		BlogPostHeader h = e.getHeader();
		assertEquals(POST, h.getType());
		assertEquals(timestamp, h.getTimestamp());
		assertEquals(timeReceived, h.getTimeReceived());
		assertEquals(messageId, h.getId());
		assertEquals(blog1.getId(), h.getGroupId());
		assertNull(h.getParentId());
		assertEquals(VERIFIED, h.getAuthorStatus());
		assertEquals(localAuthor1, h.getAuthor());
	}

	@Test
	public void testAddLocalCommentToLocalPost() throws Exception {
		Transaction txn = new Transaction(null, false);
		// The post was originally posted to blog 1, then reblogged to the
		// same blog (commenting on own post)
		BdfDictionary postMeta = BdfDictionary.of(
				new BdfEntry(KEY_TYPE, POST.getInt()),
				new BdfEntry(KEY_ORIGINAL_MSG_ID, messageId),
				new BdfEntry(KEY_AUTHOR, authorList1),
				new BdfEntry(KEY_TIMESTAMP, timestamp),
				new BdfEntry(KEY_TIME_RECEIVED, timeReceived)
		);
		Message commentMsg = getMessage(blog1.getId());
		MessageId commentId = commentMsg.getId();
		BdfDictionary commentMeta = BdfDictionary.of(
				new BdfEntry(KEY_TYPE, COMMENT.getInt()),
				new BdfEntry(KEY_COMMENT, comment),
				new BdfEntry(KEY_TIMESTAMP, timestamp),
				new BdfEntry(KEY_ORIGINAL_MSG_ID, commentId),
				new BdfEntry(KEY_ORIGINAL_PARENT_MSG_ID, messageId),
				new BdfEntry(KEY_PARENT_MSG_ID, messageId),
				new BdfEntry(KEY_AUTHOR, authorList1),
				new BdfEntry(KEY_READ, true)
		);

		context.checking(new DbExpectations() {{
			oneOf(db).transaction(with(false), withDbRunnable(txn));
			// Create the comment
			oneOf(blogPostFactory).createBlogComment(blog1.getId(),
					localAuthor1, comment, messageId, messageId);
			will(returnValue(commentMsg));
			oneOf(clientHelper).toList(localAuthor1);
			will(returnValue(authorList1));
			// Store the comment
			oneOf(clientHelper).addLocalMessage(txn, commentMsg, commentMeta,
					true, false);
			// Create the headers for the comment and its parent
			oneOf(clientHelper).parseAndValidateAuthor(authorList1);
			will(returnValue(localAuthor1));
			oneOf(authorManager).getAuthorInfo(txn, localAuthor1.getId());
			will(returnValue(ourselvesInfo));
			oneOf(clientHelper).getMessageMetadataAsDictionary(txn, messageId);
			will(returnValue(postMeta));
			oneOf(clientHelper).parseAndValidateAuthor(authorList1);
			will(returnValue(localAuthor1));
			oneOf(authorManager).getAuthorInfo(txn, localAuthor1.getId());
			will(returnValue(ourselvesInfo));
		}});

		BlogPostHeader postHeader = new BlogPostHeader(POST, blog1.getId(),
				messageId, null, timestamp, timeReceived, localAuthor1,
				ourselvesInfo, true);
		blogManager.addLocalComment(localAuthor1, blog1.getId(), comment,
				postHeader);
		context.assertIsSatisfied();

		assertEquals(1, txn.getActions().size());
		CommitAction action = txn.getActions().get(0);
		assertTrue(action instanceof EventAction);
		Event event = ((EventAction) action).getEvent();
		assertTrue(event instanceof BlogPostAddedEvent);
		BlogPostAddedEvent e = (BlogPostAddedEvent) event;
		assertEquals(blog1.getId(), e.getGroupId());

		BlogPostHeader h = e.getHeader();
		assertEquals(COMMENT, h.getType());
		assertEquals(timestamp, h.getTimestamp());
		assertEquals(timestamp, h.getTimeReceived());
		assertEquals(commentId, h.getId());
		assertEquals(blog1.getId(), h.getGroupId());
		assertEquals(messageId, h.getParentId());
		assertEquals(OURSELVES, h.getAuthorStatus());
		assertEquals(localAuthor1, h.getAuthor());

		assertTrue(h instanceof BlogCommentHeader);
		BlogPostHeader h1 = ((BlogCommentHeader) h).getParent();
		assertEquals(POST, h1.getType());
		assertEquals(timestamp, h1.getTimestamp());
		assertEquals(timeReceived, h1.getTimeReceived());
		assertEquals(messageId, h1.getId());
		assertEquals(blog1.getId(), h.getGroupId());
		assertNull(h1.getParentId());
		assertEquals(OURSELVES, h1.getAuthorStatus());
		assertEquals(localAuthor1, h1.getAuthor());

		assertEquals(h1.getId(), ((BlogCommentHeader) h).getRootPost().getId());
	}

	@Test
	public void testBlogCanBeRemoved() throws Exception {
		// check that own personal blogs can not be removed
		Transaction txn = new Transaction(null, true);
		context.checking(new Expectations() {{
			oneOf(db).startTransaction(true);
			will(returnValue(txn));
			oneOf(identityManager).getLocalAuthor(txn);
			will(returnValue(blog1.getAuthor()));
			oneOf(db).commitTransaction(txn);
			oneOf(db).endTransaction(txn);
		}});
		assertFalse(blogManager.canBeRemoved(blog1));
		context.assertIsSatisfied();

		// check that blogs of contacts can be removed
		Transaction txn2 = new Transaction(null, true);
		context.checking(new Expectations() {{
			oneOf(db).startTransaction(true);
			will(returnValue(txn2));
			oneOf(identityManager).getLocalAuthor(txn2);
			will(returnValue(blog2.getAuthor()));
			oneOf(db).commitTransaction(txn2);
			oneOf(db).endTransaction(txn2);
		}});
		assertTrue(blogManager.canBeRemoved(blog1));
		context.assertIsSatisfied();
	}

	private Blog createBlog(LocalAuthor localAuthor) {
		Group group = getGroup(CLIENT_ID, MAJOR_VERSION);
		return new Blog(group, localAuthor);
	}

	private BdfList authorToBdfList(Author a) {
		return BdfList.of(a.getFormatVersion(), a.getName(), a.getPublicKey());
	}

}