const { onUserCreated } = require('firebase-functions/v2/identity');
const { initializeApp } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');

initializeApp();

// Supabase requires this claim to map Firebase users to Postgres `authenticated`.
exports.setSupabaseRoleOnSignup = onUserCreated(async (event) => {
  await getAuth().setCustomUserClaims(event.data.uid, { role: 'authenticated' });
});
