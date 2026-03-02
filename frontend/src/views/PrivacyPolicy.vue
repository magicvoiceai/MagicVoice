<template>
  <div class="privacy-policy-container">
    <div class="content-wrapper">
      <h1>{{ t('privacyPolicy.title') }}</h1>
      <p class="update-date">{{ t('privacyPolicy.updateDate') }}</p>

      <p class="intro" v-html="t('privacyPolicy.intro')"></p>

      <section v-for="(section, key) in sections" :key="key" class="policy-section">
        <h2>{{ t(`privacyPolicy.sections.${section}.title`) }}</h2>
        <p>{{ t(`privacyPolicy.sections.${section}.content`) }}</p>
        <ul v-if="hasList(section)">
          <li v-for="(item, index) in tm(`privacyPolicy.sections.${section}.list`)" :key="index" v-html="item"></li>
        </ul>
      </section>

      <div class="contact-info">
        <h2>{{ t('privacyPolicy.sections.contact.title') }}</h2>
        <p>{{ t('privacyPolicy.sections.contact.content') }}</p>
        <p>
          <strong>{{ t('privacyPolicy.sections.contact.emailLabel') }}: </strong>
          <a href="mailto:support@magicvoice.online">support@magicvoice.online</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'

const { t, tm } = useI18n()

const sections = [
  'collection',
  'usage',
  'disclosure',
  'security',
  'thirdParty',
  'children',
  'changes'
]

const hasList = (section) => {
  const list = tm(`privacyPolicy.sections.${section}.list`)
  return Array.isArray(list) && list.length > 0
}
</script>

<style scoped>
.privacy-policy-container {
  padding: 40px 20px;
  background-color: #f9f9f9;
  min-height: 100vh;
}

.content-wrapper {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  max-width: 800px;
  margin: 0 auto;
}

h1 {
  color: #2c3e50;
  border-bottom: 2px solid #eee;
  padding-bottom: 10px;
  text-align: center;
  margin-bottom: 20px;
}

h2 {
  color: #34495e;
  margin-top: 30px;
  margin-bottom: 15px;
  border-left: 4px solid #3498db;
  padding-left: 15px;
  font-size: 1.5em;
}

p, li {
  margin-bottom: 10px;
  line-height: 1.6;
  color: #333;
}

ul {
  padding-left: 20px;
  margin-bottom: 15px;
}

li {
  margin-bottom: 8px;
}

.update-date {
  text-align: center;
  color: #7f8c8d;
  font-size: 0.9em;
  margin-bottom: 40px;
}

.contact-info {
  background-color: #e8f4fd;
  padding: 20px;
  border-radius: 5px;
  margin-top: 40px;
}

.intro {
  margin-bottom: 20px;
}

@media (max-width: 600px) {
  .privacy-policy-container {
    padding: 0;
    background-color: #fff;
  }
  
  .content-wrapper {
    padding: 15px;
    border-radius: 0;
    box-shadow: none;
    max-width: 100%;
  }
}
</style>
