<template>
  <div class="policy-container">
    <div class="content-wrapper">
      <h1>{{ t('refundPolicy.title') }}</h1>
      <p class="update-date">{{ t('refundPolicy.updateDate') }}</p>

      <p v-html="t('refundPolicy.intro')"></p>

      <div class="notice-card">
        <strong>{{ t('refundPolicy.corePrinciple.title') }}</strong><br>
        {{ t('refundPolicy.corePrinciple.content') }}
      </div>

      <section v-for="(section, key) in sectionKeys" :key="key" class="policy-section">
        <h2>{{ t(`refundPolicy.sections.${section}.title`) }}</h2>
        <p v-html="t(`refundPolicy.sections.${section}.content`)"></p>
        <ul v-if="hasList(section)">
          <li v-for="(item, idx) in tm(`refundPolicy.sections.${section}.list`)" :key="idx" v-html="item"></li>
        </ul>
        <p v-if="hasFooter(section)" class="section-footer">{{ t(`refundPolicy.sections.${section}.footer`) }}</p>
      </section>

      <div class="contact-box">
        <h3>{{ t('refundPolicy.contact.title') }}</h3>
        <p>{{ t('refundPolicy.contact.intro') }}</p>
        <ol v-if="hasContactList">
          <li v-for="(item, idx) in tm('refundPolicy.contact.list')" :key="idx" v-html="item"></li>
        </ol>
        <p>
          {{ t('refundPolicy.contact.emailLabel') }}
          <a :href="`mailto:${t('refundPolicy.contact.email')}`">{{ t('refundPolicy.contact.email') }}</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'

const { t, tm } = useI18n()

const sectionKeys = [
  'nonRefundable',
  'compensation',
  'dispute',
  'changes'
]

const hasList = (section) => {
  const list = tm(`refundPolicy.sections.${section}.list`)
  return Array.isArray(list) && list.length > 0
}

const hasFooter = (section) => {
  const key = `refundPolicy.sections.${section}.footer`
  return !!t(key) && t(key) !== key
}

const hasContactList = () => {
  const list = tm('refundPolicy.contact.list')
  return Array.isArray(list) && list.length > 0
}
</script>

<style scoped>
.policy-container {
  padding: 40px 20px;
  background-color: #f8fafc;
  min-height: 100vh;
}

.content-wrapper {
  background-color: #fff;
  padding: 45px;
  border-radius: 12px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.05);
  border: 1px solid #e2e8f0;
  max-width: 800px;
  margin: 0 auto;
}

h1 {
  color: #1e293b;
  text-align: center;
  font-size: 2em;
  margin-bottom: 10px;
}

.update-date {
  text-align: center;
  color: #94a3b8;
  font-size: 0.9em;
  margin-bottom: 40px;
}

.policy-section {
  margin-bottom: 30px;
}

h2 {
  color: #0f172a;
  font-size: 1.3em;
  border-left: 4px solid #ef4444; /* 红色强调退款政策的严肃性 */
  padding-left: 15px;
  margin-top: 30px;
  margin-bottom: 15px;
}

.notice-card {
  background-color: #fef2f2;
  border: 1px solid #fee2e2;
  color: #991b1b;
  padding: 20px;
  border-radius: 8px;
  margin: 20px 0;
}

ul, ol {
  padding-left: 20px;
  margin-bottom: 15px;
}

li {
  margin-bottom: 8px;
  color: #444;
}

p {
  line-height: 1.7;
  color: #444;
  margin-bottom: 15px;
}

.contact-box {
  background-color: #f1f5f9;
  padding: 25px;
  border-radius: 8px;
  margin-top: 40px;
  border: 1px solid #e2e8f0;
}

.contact-box h3 {
  margin-top: 0;
  color: #334155;
  margin-bottom: 15px;
}

strong { color: #0f172a; }
a { color: #3b82f6; text-decoration: none; }
a:hover { text-decoration: underline; }

@media (max-width: 600px) {
  .policy-container {
    padding: 0;
    background-color: #fff;
  }
  
  .content-wrapper {
    padding: 15px;
    border-radius: 0;
    box-shadow: none;
    border: none;
    max-width: 100%;
  }
}
</style>
