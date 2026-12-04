// One-time admin script for existing Firebase users.
// Run only in a trusted local environment after `firebase login` and
// `firebase use billa-3e016`; never commit service-account JSON files.
const { initializeApp } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');

initializeApp();

async function main() {
  let pageToken;
  do {
    const page = await getAuth().listUsers(1000, pageToken);
    for (const user of page.users) {
      await getAuth().setCustomUserClaims(user.uid, {
        ...(user.customClaims || {}),
        role: 'authenticated',
      });
    }
    pageToken = page.pageToken;
  } while (pageToken);
  console.log('Supabase role claim applied to existing Firebase users.');
}

main().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
