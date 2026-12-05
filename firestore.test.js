const { test, describe, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');
const { initializeTestEnvironment, assertSucceeds, assertFails } = require('@firebase/rules-unit-testing');
const firebase = require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/app');
require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/firestore');

const PROJECT_ID = 'gen-lang-client-0072365360';
const DATABASE_ID = 'ai-studio-android-barrahal-4876d36b-4a65-421d-bcee-522c24c9c0e6';
const EMULATOR_HOST = '127.0.0.1';
const EMULATOR_PORT = 8085;

let testEnv;

const serverTs = () => firebase.firestore.FieldValue.serverTimestamp();

function validUserProfile(userId, name = 'عبدالكريم') {
  return {
    userId,
    displayName: name,
    lastRoomCode: '',
    soundEnabled: true,
    languageCode: 'ar',
    createdAt: serverTs(),
    updatedAt: serverTs(),
  };
}

function validRoom(roomCode, hostUid, memberUids = [hostUid]) {
  return {
    roomCode,
    hostUid,
    memberUids,
    mode: 'CLASSIC',
    totalRounds: 3,
    currentRound: 1,
    selectedCategoryIds: ['food', 'animals'],
    multipleOutsiders: false,
    tvDisplayMode: false,
    chatEnabled: true,
    micEnabled: true,
    status: 'LOBBY',
    currentCategoryId: 'food',
    questionText: '',
    insiderPrompt: '',
    outsiderPrompt: '',
    currentTurnUid: '',
    revealedSecretWord: '',
    outsiderUids: [],
    guessOptions: [],
    outsiderGuess: '',
    mostVotedUids: [],
    createdAt: serverTs(),
    updatedAt: serverTs(),
  };
}

function validPlayer(uid, roomCode, name) {
  return {
    uid,
    roomCode,
    name,
    score: 0,
    lastDelta: 0,
    lastReason: '',
    colorIndex: 0,
    isReady: false,
    answer: '',
    voteTargetUid: '',
    joinedAt: serverTs(),
    updatedAt: serverTs(),
  };
}

describe('Barra Al-Salfah Firestore Rules', () => {
  before(async () => {
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        rules: fs.readFileSync('firestore.rules', 'utf8'),
        host: EMULATOR_HOST,
        port: EMULATOR_PORT,
      },
    });
  });

  after(async () => {
    if (testEnv) await testEnv.cleanup();
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  test('Denies unauthenticated reads and writes', async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    await assertFails(anonDb.doc('rooms/2YG6').get());
    await assertFails(anonDb.doc('users/u1').set(validUserProfile('u1')));
  });

  test('User profile enforces owner-only access and field immutability', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
    const bobDb = testEnv.authenticatedContext('bob').firestore(DATABASE_ID);

    await assertSucceeds(aliceDb.doc('users/alice').set(validUserProfile('alice')));
    await assertFails(bobDb.doc('users/alice').get());
    await assertFails(bobDb.doc('users/alice').set(validUserProfile('alice', 'حرامي')));
    await assertSucceeds(aliceDb.doc('users/alice').update({
      displayName: 'سالم',
      lastRoomCode: '2YG6',
      updatedAt: serverTs(),
    }));
  });

  test('Room creation, joining, private secrets, players, chat, and strokes work with strict isolation', async () => {
    const hostDb = testEnv.authenticatedContext('host1').firestore(DATABASE_ID);
    const p2Db = testEnv.authenticatedContext('player2').firestore(DATABASE_ID);
    const strangerDb = testEnv.authenticatedContext('stranger').firestore(DATABASE_ID);

    // Host creates room 2YG6
    await assertSucceeds(hostDb.doc('rooms/2YG6').set(validRoom('2YG6', 'host1')));
    await assertSucceeds(hostDb.doc('rooms/2YG6/players/host1').set(validPlayer('host1', '2YG6', 'عبدالكريم')));

    // Player2 looks up room by 4-char code & joins
    await assertSucceeds(p2Db.doc('rooms/2YG6').get());
    await assertSucceeds(p2Db.doc('rooms/2YG6').update({
      memberUids: ['host1', 'player2'],
      updatedAt: serverTs(),
    }));
    await assertSucceeds(p2Db.doc('rooms/2YG6/players/player2').set(validPlayer('player2', '2YG6', 'سالم')));

    // Player2 cannot hijack room settings or hostUid
    await assertFails(p2Db.doc('rooms/2YG6').update({
      mode: 'DRAWING',
      updatedAt: serverTs(),
    }));

    // Stranger cannot read players or chat or join when not in memberUids
    await assertFails(strangerDb.collection('rooms/2YG6/players').get());
    await assertFails(strangerDb.doc('rooms/2YG6/messages/m1').set({
      messageId: 'm1',
      senderUid: 'stranger',
      senderName: 'دخيل',
      text: 'سلام',
      createdAt: serverTs(),
    }));

    // Members can list players & send chat & draw strokes
    await assertSucceeds(p2Db.collection('rooms/2YG6/players').get());
    await assertSucceeds(p2Db.doc('rooms/2YG6/messages/m1').set({
      messageId: 'm1',
      senderUid: 'player2',
      senderName: 'سالم',
      text: 'جاهزين يا شباب؟',
      createdAt: serverTs(),
    }));
    await assertSucceeds(hostDb.collection('rooms/2YG6/messages').get());

    await assertSucceeds(p2Db.doc('rooms/2YG6/strokes/s1').set({
      strokeId: 's1',
      playerUid: 'player2',
      playerName: 'سالم',
      colorArgb: 4281909240,
      pointsX: [0.1, 0.2, 0.3],
      pointsY: [0.4, 0.5, 0.6],
      roundNumber: 1,
      createdAt: serverTs(),
    }));
    await assertSucceeds(hostDb.collection('rooms/2YG6/strokes').get());

    // Members can share compressed voice clips and strangers cannot
    await assertFails(strangerDb.doc('rooms/2YG6/voiceClips/vc_bad').set({
      clipId: 'vc_bad',
      senderUid: 'stranger',
      senderName: 'دخيل',
      audioB64: 'AAAAAAAAAAAAAAAAAAAA',
      sampleRate: 16000,
      durationMs: 1200,
      createdAt: serverTs(),
    }));
    await assertSucceeds(p2Db.doc('rooms/2YG6/voiceClips/vc_1').set({
      clipId: 'vc_1',
      senderUid: 'player2',
      senderName: 'سالم',
      audioB64: 'AAAAAAAAAAAAAAAAAAAA',
      sampleRate: 16000,
      durationMs: 1200,
      createdAt: serverTs(),
    }));
    await assertSucceeds(hostDb.collection('rooms/2YG6/voiceClips').get());

    // Host assigns secret roles; each player can ONLY read their own secret doc
    await assertSucceeds(hostDb.doc('rooms/2YG6/secrets/host1').set({
      playerUid: 'host1',
      roomCode: '2YG6',
      isOutsider: false,
      categoryTitle: 'أكل ومشروبات',
      secretWord: 'شاورما',
      promptText: 'اكتب صوصك المفضل',
      roundNumber: 1,
      updatedAt: serverTs(),
    }));
    await assertSucceeds(hostDb.doc('rooms/2YG6/secrets/player2').set({
      playerUid: 'player2',
      roomCode: '2YG6',
      isOutsider: true,
      categoryTitle: 'أكل ومشروبات',
      secretWord: '',
      promptText: 'اكتب أكلة سريعة',
      roundNumber: 1,
      updatedAt: serverTs(),
    }));

    await assertSucceeds(p2Db.doc('rooms/2YG6/secrets/player2').get());
    await assertFails(p2Db.doc('rooms/2YG6/secrets/host1').get());
    await assertFails(hostDb.collection('rooms/2YG6/secrets').get());

    // Player2 cannot inflate their own score
    await assertFails(p2Db.doc('rooms/2YG6/players/player2').update({
      score: 9999,
      updatedAt: serverTs(),
    }));

    // Host CAN award score to Player2
    await assertSucceeds(hostDb.doc('rooms/2YG6/players/player2').update({
      score: 100,
      lastDelta: 100,
      lastReason: 'تمويه ناجح',
      updatedAt: serverTs(),
    }));
  });

  test('Atomic batch room+player creation succeeds and rejects non-member batch forgery', async () => {
    const hostDb = testEnv.authenticatedContext('host99').firestore(DATABASE_ID);
    const strangerDb = testEnv.authenticatedContext('stranger99').firestore(DATABASE_ID);

    const goodBatch = hostDb.batch();
    goodBatch.set(hostDb.doc('rooms/9KLP'), validRoom('9KLP', 'host99'));
    goodBatch.set(hostDb.doc('rooms/9KLP/players/host99'), validPlayer('host99', '9KLP', 'عبدالكريم'));
    await assertSucceeds(goodBatch.commit());

    const badBatch = strangerDb.batch();
    badBatch.set(strangerDb.doc('rooms/8MNP'), validRoom('8MNP', 'host99', ['host99']));
    badBatch.set(strangerDb.doc('rooms/8MNP/players/stranger99'), validPlayer('stranger99', '8MNP', 'دخيل'));
    await assertFails(badBatch.commit());
  });
});
