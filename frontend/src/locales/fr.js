export default {
  common: {
    appName: 'MagicVoice',
    close: 'Fermer',
    subtitle: 'Système de service client intelligent',
    backHome: 'Retour à l\'accueil',
    delete: 'Supprimer',
    cancel: 'Annuler',
    confirm: 'Confirmer',
    save: 'Enregistrer',
    warning: 'Avertissement',
    tips: 'Conseils',
    loginRequired: 'Veuillez vous connecter pour continuer',
    deleteSuccess: 'Supprimé avec succès',
    deleteFailed: 'Échec de la suppression',
    saveSuccess: 'Enregistré avec succès',
    saveFailed: 'Échec de l\'enregistrement',
    index: 'N°',
    cookieDisabledTitle: 'Cookies désactivés',
    cookieDisabledMessage: 'Votre navigateur a désactivé les cookies. Ce site nécessite des cookies pour fonctionner correctement (par exemple, pour la connexion). Veuillez activer les cookies dans les paramètres de votre navigateur et rafraîchir la page.'
  },
  nav: {
    home: 'Accueil',
    audioTTS: 'Création Audio',
    myVoiceModels: 'Mes Modèles Vocaux',
    modelPlaza: 'Place des Modèles',
    knowledgeBase: 'Base de Connaissances',
    customerService: 'Service',
    tasks: 'Gestion des Tâches',
    login: 'Connexion',
    logout: 'Déconnexion',
    logoutSuccess: 'Déconnexion réussie',
    language: 'Langue',
    userProfile: 'Profil',
    recharge: 'Recharger'
  },
  home: {
    welcome: 'MagicVoice',
    subtitle: 'Redéfinir les possibilités infinies du son',
    promotion: "Nouveaux utilisateurs, connectez-vous pour obtenir 300 crédits, n'expire jamais !",
    description: "MagicVoice se consacre à l'exploration des frontières de la technologie vocale. Nous intégrons continuellement les modèles d'IA les plus avancés au monde, en nous concentrant sur les applications de pointe dans la synthèse vocale, le clonage de voix et le traitement audio. Grâce à des algorithmes d'apprentissage profond et à une ingénierie vocale raffinée, nous fournissons d'excellentes solutions audio aux créateurs, aux développeurs et aux entreprises, rendant chaque son riche en texture et créant pour vous une expérience audio de haute qualité. Qu'il s'agisse d'une personnalisation vocale ou d'une production audio de niveau professionnel, MagicVoice est votre partenaire vocal intelligent de confiance."
  },
  login: {
    title: 'Connexion',
    email: 'E-mail',
    emailPlaceholder: "vous{'@'}exemple.com",
    loginBtn: 'Obtenir le lien de connexion',
    linkSent: 'Lien envoyé',
    or: 'ou',
    loginWithGoogle: 'Se connecter avec Google',
    loginWithGitHub: 'Se connecter avec GitHub',
    loginSuccess: 'Connexion réussie',
    magicLinkSent: 'Un lien de connexion a été envoyé à votre adresse e-mail, cliquez dessus pour vous connecter directement',
    fail: 'Échec de la connexion',
    newUserWelcome: 'Bienvenue ! 300 crédits initiaux vous ont été offerts.',
    googleLoginNotImplemented: 'La connexion Google n\'est pas implémentée',
    githubLoginNotImplemented: 'La connexion GitHub n\'est pas implémentée',
    useEmailLogin: 'Se connecter par e-mail',
    collapseEmailLogin: 'Réduire la connexion par e-mail'
  },
  emailVerify: {
    verifying: 'Vérification du lien de connexion...',
    pleaseWait: 'Veuillez patienter',
    success: 'Connexion réussie',
    redirecting: 'Redirection vers la page d\'accueil...',
    failed: 'Échec de la vérification',
    invalidOrExpired: 'Le lien de connexion est invalide ou a expiré, veuillez en demander un nouveau',
    backToLogin: 'Retour à la page de connexion'
  },
  register: {
    title: 'Inscription',
    subtitle: 'Créer un nouveau compte',
    username: 'Nom d\'utilisateur',
    usernamePlaceholder: 'Entrez le nom d\'utilisateur',
    email: 'E-mail',
    emailPlaceholder: 'Entrez l\'e-mail',
    password: 'Mot de passe',
    passwordPlaceholder: 'Entrez le mot de passe',
    confirmPassword: 'Confirmer le mot de passe',
    confirmPasswordPlaceholder: 'Entrez à nouveau le mot de passe',
    agreement: 'J\'ai lu et j\'accepte les',
    terms: 'Conditions d\'utilisation',
    privacy: 'Politique de confidentialité',
    registerBtn: 'S\'inscrire',
    loginLink: 'Déjà un compte ?',
    loginBtn: 'Se connecter maintenant',
    success: 'Inscription réussie',
    fail: 'Échec de l\'inscription',
    passwordMismatch: 'Les mots de passe ne correspondent pas'
  },
  audioTTS: {
    title: 'Création Audio',
    subtitle: 'Clonage de voix et Design vocal',
    download: 'Télécharger l\'audio',
    downloadSuccess: 'Téléchargement réussi',
    preview: 'Lire',
    noAudioToPreview: 'Aucun audio à lire',
    playingAudio: 'Lecture de l\'audio',
    audioCleared: 'Audio effacé',
    language: {
      auto: 'Détection auto',
      chinese: 'Chinois',
      english: 'Anglais',
      japanese: 'Japonais',
      korean: 'Coréen',
      french: 'Français',
      german: 'Allemand',
      spanish: 'Espagnol',
      portuguese: 'Portugais',
      russian: 'Russe'
    },
    tab: {
      voiceCloning: 'Clonage de voix',
      voiceDesign: 'Design vocal',
      voiceConvert: 'Changeur de voix'
    },
    polling: {
      generating: 'Génération en cours...'
    },
    voiceCloning: {
      description: 'La technologie de clonage de voix par IA la plus rapide et la plus précise disponible aujourd\'hui. Découvrez le clonage de voix de haute qualité avec seulement 3 secondes d\'audio !',
      refSource: 'Source de référence',
      refSourceDesc: 'Téléchargez ou enregistrez la voix que vous souhaitez cloner',
      genTarget: 'Texte cible',
      genTargetDesc: 'Entrez le texte que vous souhaitez générer',
      refAudio: 'Audio de référence',
      dragDropOrClick: 'Faites glisser et déposez le fichier audio ici, ou cliquez sur le bouton ci-dessous',
      browseFiles: 'Parcourir les fichiers',
      record: 'Démarrer l\'enregistrement',
      stopRecord: 'Arrêter l\'enregistrement',
      recording: 'Enregistrement...',
      clear: 'Effacer',
      supportedFormats: 'Formats supportés : WAV, MP3, OGG, M4A',
      recordedAudio: 'Audio enregistré',
      refText: 'Texte de référence',
      refTextPlaceholder: 'Entrez le texte de référence (optionnel)',
      language: 'Langue',
      targetText: 'Texte cible',
      targetTextPlaceholder: 'Entrez le texte à générer (max 1000 caractères)',
      generate: 'Générer la voix',
      generateSuccess: 'Génération réussie',
      generateFailed: 'Échec de la génération',
      invalidFormat: 'Seuls les formats audio sont supportés',
      pleaseSelectAudio: 'Veuillez sélectionner un audio de référence ou enregistrer',
      pleaseEnterTargetText: 'Veuillez entrer le texte cible',
      recordingStarted: 'Enregistrement démarré',
      recordingStopped: 'Enregistrement arrêté',
      recordingFailed: 'Échec de l\'enregistrement, vérifiez les permissions du micro',
      fileSelected: 'Fichier sélectionné',
      cleared: 'Audio effacé',
      play: 'Lire',
      pause: 'Pause',
      stop: 'Arrêter',
      start: 'Début (sec)',
      end: 'Fin (sec)',
      trimmed: 'Coupé',
      resetTrim: 'Réinitialiser la coupe',
      applyTrim: 'Appliquer la coupe',
      trimApplied: 'Coupe appliquée',
      trimFailed: 'Échec de la coupe',
      trimReset: 'Coupe réinitialisée'
    },
    audioComponent: {
      recording: 'Enregistrement...',
      stopRecording: 'Arrêter l\'enregistrement',
      audioReady: 'Échantillon audio prêt',
      tips: {
        quality: 'Utilisez un son de haute qualité sans bruit de fond',
        duration: 'Durée : {min}-{max}s (optimal {optimal}s)',
        speech: 'Parlez naturellement à un rythme normal',
        format: 'Pris en charge : MP3, WAV, M4A, OGG (Max 10MB)'
      },
      error: {
        duration: 'Durée audio non respectée. Veuillez télécharger {min} à {max} secondes d\'audio. Actuel : {current}s',
        readFailed: 'Impossible de lire le fichier audio',
        microphoneAccess: 'Impossible d\'accéder au microphone'
      }
    },
    voiceDesign: {
      description: 'Pas besoin d\'enregistrement — décrivez simplement la voix que vous imaginez, et laissez l\'IA créer une voix unique exclusivement pour vous !',
      language: 'Langue',
      voiceDesc: 'Description de la voix',
      genContent: 'Contenu de génération',
      voiceDescription: 'Description de la voix',
      voiceDescriptionPlaceholder: 'Décrivez les caractéristiques vocales souhaitées, par ex. jeune voix féminine, douce, claire, magnétique, etc.',
      targetText: 'Texte cible',
      targetTextPlaceholder: 'Entrez le texte à générer (max 1000 caractères)',
      generate: 'Générer la voix',
      generateSuccess: 'Génération réussie',
      generateFailed: 'Échec de la génération',
      pleaseEnterTargetText: 'Veuillez entrer le texte cible',
      pleaseEnterVoiceDescription: 'Veuillez entrer une description de la voix',
      taskSubmitted: 'Tâche soumise, traitement en arrière-plan',
      submitFailed: 'Échec de la soumission de la tâche',
      checkTasks: 'Vous pouvez suivre la progression sur la page de gestion des tâches'
    },
    voiceConvert: {
      description: 'Convertir le style vocal d\'un audio source vers le timbre d\'un audio de référence.',
      sourceAudio: 'Audio source',
      sourceAudioDesc: 'Téléchargez l\'audio original dont vous souhaitez changer la voix (max 30s)',
      targetAudio: 'Audio de référence',
      targetAudioDesc: 'Téléchargez l\'audio de la voix cible que vous souhaitez imiter (3~20s)',
      convertStyle: 'Style de conversion',
      convertStyleDesc: 'Conserver l\'émotion et le style de l\'audio source (activer pour tenter la conversion de style)',
      generate: 'Commencer la conversion',
      generateSuccess: 'Conversion réussie',
      submitFailed: 'Échec de la soumission',
      pleaseSelectSourceAudio: 'Veuillez télécharger l\'audio source',
      pleaseSelectTargetAudio: 'Veuillez télécharger l\'audio de référence',
      creditsCost: 'Coût estimé : {cost} crédits'
    },
    viewTasks: 'Voir les tâches'
  },
  taskManager: {
    title: 'Gestion des Tâches',
    refresh: 'Actualiser',
    all: 'Toutes les tâches',
    empty: 'Aucune tâche',
    taskId: 'ID de tâche',
    speechText: 'Texte vocal',
    createdAt: 'Créé le',
    startedAt: 'Démarré le',
    completedAt: 'Terminé le',
    progress: 'Progression',
    error: 'Erreur',
    viewResult: 'Voir le résultat',
    download: 'Télécharger',
    retry: 'Réessayer',
    copyId: 'Copier l\'ID',
    taskTypes: {
      voiceClone: 'Clonage de voix',
      voiceDesign: 'Design vocal',
      modelGenerate: 'Génération de modèle',
      voiceConvert: 'Changeur de voix'
    },
    status: {
      pending: 'En attente',
      running: 'En cours',
      completed: 'Terminé',
      failed: 'Échec'
    },
    viewResultFailed: 'Échec de l\'affichage du résultat',
    downloadSuccess: 'Téléchargement réussi',
    downloadFailed: 'Échec du téléchargement',
    retryNotImplemented: 'La fonction de réessai n\'est pas encore implémentée',
    copySuccess: 'ID copié avec succès',
    copyFailed: 'Échec de la copie de l\'ID',
    creditsUsed: '{amount} crédits utilisés',
    generatedAudio: 'Audio généré'
  },
  knowledgeBase: {
    title: 'Base de Connaissances',
    subtitle: 'Téléchargez des documents et construisez une base de connaissances d\'entreprise',
    tab: {
      upload: 'Téléchargement de document',
      manage: 'Gestion de la BC',
      vectorize: 'Configuration de vectorisation'
    }
  },
  customerService: {
    title: 'Intégration du Service Client',
    subtitle: 'Configurer et gérer l\'intégration du service client intelligent',
    tab: {
      channels: 'Configuration des canaux',
      ai: 'Configuration de l\'IA',
      sessions: 'Gestion des sessions',
      monitor: 'Moniteur en temps réel'
    }
  },
  userProfile: {
    title: 'Profil Utilisateur',
    tabs: {
      info: 'Info',
      pointsHistory: 'Historique des crédits',
      orders: 'Commandes',
      orderHistory: 'Historique des commandes'
    },
    userInfo: {
      title: 'Informations de base',
      username: 'Nom d\'utilisateur',
      email: 'E-mail',
      registerDate: 'Date d\'inscription',
      lastLogin: 'Dernière connexion'
    },
    points: {
      title: 'Crédits actuels',
      unit: 'crédits',
      totalEarned: 'Total gagné',
      totalUsed: 'Total utilisé',
      estimated: 'Coût estimé',
      insufficient: 'Crédits insuffisants. Requis : {required}, disponible : {current}',
      activeTaskExists: 'Vous avez une tâche en cours. Veuillez attendre qu\'elle soit terminée avant d\'en soumettre une nouvelle.',
      recharge: 'Recharger'
    },
    pointsHistory: {
      id: 'ID',
      type: 'Type',
      earn: 'Gagné',
      use: 'Utilisé',
      amount: 'Montant',
      description: 'Description',
      createdAt: 'Date'
    },
    orders: {
      orderNo: 'N° de commande',
      productName: 'Nom du produit',
      amount: 'Montant',
      status: 'Statut',
      createdAt: 'Date de création',
      action: 'Action',
      viewDetail: 'Voir les détails'
    },
    orderHistory: {
      orderNo: 'N° de commande',
      productName: 'Nom du produit',
      amount: 'Montant',
      status: 'Statut',
      paidAt: 'Payé le',
      completedAt: 'Terminé le',
      action: 'Action',
      viewDetail: 'Voir les détails'
    },
    orderStatus: {
      pending: 'En attente',
      paid: 'Payé',
      processing: 'Traitement en cours',
      completed: 'Terminé',
      cancelled: 'Annulé',
      refunded: 'Remboursé',
      failed: 'Échec',
      expired: 'Expiré'
    },
    messages: {
      fetchPointsFailed: 'Échec de la récupération des crédits',
      fetchHistoryFailed: 'Échec de la récupération de l\'historique',
      fetchOrdersFailed: 'Échec de la récupération des commandes',
      viewDetailNotImplemented: 'La vue détaillée n\'est pas encore implémentée'
    }
  },
  modelPlaza: {
    title: 'Place des Modèles',
    subtitle: 'Explorez et utilisez des modèles vocaux publics',
    noModels: 'Aucun modèle public trouvé',
    fetchFailed: 'Échec de la récupération de la liste des modèles',
    playError: 'Échec de la lecture audio',
    usageCount: 'utilisations'
  },
  myVoiceModels: {
    title: 'Mes Modèles Vocaux',
    subtitle: 'Gérez vos modèles vocaux personnalisés',
    all: 'Tous',
    temporary: 'Temporaire',
    custom: 'Personnalisé',
    noModels: 'Aucun modèle vocal trouvé',
    use: 'Utiliser',
    fetchFailed: 'Échec de la récupération des modèles vocaux',
    noPreview: 'Aucun aperçu audio disponible pour ce modèle',
    playError: 'Échec de la lecture audio',
    deleteConfirm: 'Êtes-vous sûr de vouloir supprimer ce modèle vocal ?',
    public: 'Public',
    private: 'Privé',
    viewDescription: 'Voir la description',
    voiceDescription: 'Description de la voix',
    saveModel: 'Enregistrer comme modèle',
    modelName: 'Nom du modèle',
    modelNamePlaceholder: 'Entrez le nom du modèle',
    modelDesc: 'Description du modèle',
    modelDescPlaceholder: 'Entrez une description (optionnel)',
    saveModelCost: 'L\'enregistrement de ce modèle coûtera environ {cost} crédits',
    saveSuccess: 'Enregistré avec succès',
    saveFailed: 'Échec de l\'enregistrement',
    sourceType: 'Type de source',
    sourceCLONE: 'Clonage de voix',
    sourceDESIGN: 'Design vocal',
    createModel: 'Créer un modèle',
    generateSpeech: 'Générer la parole',
    upgradePro: 'Passer à Pro',
    limitInfo: 'Limite de 1000 caractères par génération. Disponible : 1000 caractères.',
    enterPlaceholder: 'Entrez ce que vous voulez dire avec votre voix...',
    editModel: 'Modifier le modèle',
    publishTitle: 'Modifier le modèle vocal',
    publishSubtitle: 'Remplissez les détails pour partager votre modèle',
    visibility: 'Visibilité',
    publicDesc: 'Tout le monde peut trouver et utiliser votre modèle',
    unlisted: 'Privé',
    unlistedDesc: 'Vous seul pouvez utiliser ce modèle',
    onlyCloneCanBePublic: 'Seuls les modèles de clonage peuvent être publics',
    privateDesc: 'Vous seul avez accès à ce modèle vocal',
    coverImage: 'Image de couverture',
    coverDesc: 'Nous recommandons une image carrée (ratio 1:1). L\'image sera redimensionnée en 512x512 pixels.',
    addTags: 'Ajouter des tags',
    tagPlaceholder: 'Ajouter des tags, appuyez sur Entrée pour confirmer',
    recommendedTags: 'Tags recommandés',
    nextStep: 'Suivant',
    prevStep: 'Précédent',
    cropTitle: 'Recadrer la couverture',
    cropConfirm: 'Terminer le recadrage',
    clickToUpload: 'Cliquez pour télécharger',
    usageCount: 'utilisations',
    voiceGenerator: 'Générateur de voix',
    originalVoice: 'Voix originale',
    usageCountFormat: '{count} utilisations',
    tempModel: 'Modèle temporaire',
    unknownUser: 'Utilisateur inconnu',
    enterPlaceholder: 'Entrez ce que vous voulez dire avec votre voix...'
  },
  recharge: {
    title: 'Recharger',
    subtitle: 'Acheter des crédits',
    currentCredits: 'Crédits actuels',
    selectPlan: 'Choisir un forfait',
    plans: {
      basic: 'Basique',
      standard: 'Standard',
      premium: 'Premium'
    },
    buy: 'Acheter maintenant',
    success: 'Achat réussi',
    failed: 'Échec de l\'achat',
    mockSuccess: '(Simulé) Recharge réussie ! Crédits ajoutés.',
    paymentDesc: 'Payez ${amount} pour obtenir {credits} crédits',
    mostPopular: 'Plus populaire',
    bestValue: 'Meilleure offre',
    vipTip: 'Recharge any amount to become a permanent VIP and unlock up to 1000 characters for text-to-speech generation.'
  },
  payment: {
    success: {
      title: 'Paiement réussi',
      description: 'Votre paiement a été effectué. Les crédits seront ajoutés à votre compte dans quelques minutes.',
      checking: 'Vérification du résultat du paiement...',
      backToDashboard: 'Retour au tableau de bord'
    }
  },
  userLevel: {
    normal: 'Normal User',
    vip: 'VIP User'
  },
  footer: {
    slogan: 'La voix IA la plus humaine',
    recharge: 'Recharger',
    privacy: 'Confidentialité',
    terms: 'Conditions',
    refund: 'Remboursement',
    contact: 'Contact',
    contactDialog: {
      title: 'Contactez-nous',
      content: "Si vous avez des questions sur les tâches, veuillez nous contacter : support{'@'}magicvoice.online"
    }
  },
  privacyPolicy: {
    title: 'Politique de Confidentialité',
    updateDate: 'Dernière mise à jour: 20 Février 2026',
    intro: 'Welcome to <strong>MagicVoice.online</strong> (hereinafter referred to as "Company", "we", "us" or "our")! We operate the website <a href="https://magicvoice.online">https://magicvoice.online</a> (hereinafter referred to as "Website" or "Site"). This page aims to explain our policies regarding the collection, use, and disclosure of personal data when you use our Website, as well as the rights you have regarding this data.',
    sections: {
      collection: {
        title: '1. Information Collection',
        content: 'We collect various types of information from and about users of our Website, including:',
        list: [
          '<strong>Personal Information:</strong> While using our Website, we may ask you to provide certain personally identifiable information that can be used to contact or identify you. This may include, but is not limited to: your email address, name, phone number, and postal address.',
          '<strong>Usage Data:</strong> We may also collect information on how the Website is accessed and used. This includes your IP address, browser type, browser version, pages visited, time and date of your visit, time spent on pages, unique device identifiers, and other diagnostic data.',
          '<strong>Cookies and Tracking Technologies:</strong> We use cookies, web beacons, and related tracking technologies to understand your activity on our Website. This helps us optimize user experience and continuously improve our services.'
        ]
      },
      usage: {
        title: '2. Information Usage',
        content: 'The information we collect will be used for the following purposes:',
        list: [
          'To provide, maintain, and improve our Website and services;',
          'To respond to your requests and provide customer support;',
          'To send you notifications about products, services, offers, promotions, and events;',
          'To monitor and analyze trends, usage, and activities related to our Website;',
          'To detect, investigate, and prevent fraudulent transactions and other illegal activities;',
          'To comply with legal obligations and enforce our Terms of Service;',
          'To fulfill other specific purposes as informed when collecting the information.'
        ]
      },
      disclosure: {
        title: '3. Information Disclosure',
        content: 'We may share your information in the following circumstances:',
        list: [
          '<strong>Third-Party Service Providers:</strong> Shared with vendors who provide services on our behalf (e.g., payment processors, cloud hosting providers, email service providers).',
          '<strong>Partners:</strong> Shared with our affiliates, partners, and other third parties for marketing and advertising purposes.',
          '<strong>Legal Requirements:</strong> If we believe that disclosing information is necessary to comply with applicable laws, regulations, legal processes, or government requests, or to investigate and prevent potential illegal activities, fraud, or security issues.'
        ]
      },
      security: {
        title: '4. Data Security',
        content: 'While we take reasonable commercial measures to ensure the security of your information, please note that no method of transmission over the Internet or method of electronic storage is 100% secure. We cannot guarantee the absolute security of your information.'
      },
      thirdParty: {
        title: '5. Third-Party Website Links',
        content: 'This Website may contain links to third-party websites not operated by us. If you click on such a link, you will be directed to that third party\'s site. We strongly advise you to review the Privacy Policy of every site you visit. We assume no responsibility for the content, privacy policies, or practices of any third-party sites or services.'
      },
      children: {
        title: '6. Children\'s Privacy',
        content: 'Our Website is not intended for individuals <strong>under the age of 13</strong>. We do not knowingly collect personal information from children under 13. If you are a parent or guardian and you are aware that your child has provided us with personal information, please contact us immediately so that we can take necessary actions to remove such information.'
      },
      changes: {
        title: '7. Changes to Privacy Policy',
        content: 'We may update this Privacy Policy from time to time. Any changes will be posted directly on this page. We advise you to review this Privacy Policy periodically to stay informed about how we are protecting your personal information.'
      },
      contact: {
        title: '8. Contact Us',
        content: 'If you have any questions, concerns, or feedback about this Privacy Policy, please contact us via:',
        emailLabel: 'Email'
      }
    }
  },
  faq: {
    title: 'Questions Fréquentes (FAQ)',
    subtitle: 'Nous avons rassemblé les réponses aux questions les plus fréquentes sur la technologie de clonage de voix par IA',
    questions: [
      {
        q: 'Comment commencer à utiliser le clonage de voix par IA ?',
        a: "Visitez notre page de clonage de voix par IA (https://magicvoice.online) et téléchargez un fichier audio ou enregistrez un échantillon de 3 secondes directement dans votre navigateur. En quelques secondes, notre IA générera votre clone vocal personnalisé."
      },
      {
        q: 'Puis-je utiliser les voix générées à des fins commerciales ?',
        a: 'Seuls les utilisateurs payants peuvent utiliser les voix générées pour des projets commerciaux. Les utilisateurs gratuits sont limités à un usage personnel non commercial. Lors du clonage de la voix d\'autres personnes, veuillez respecter les lois en vigueur et obtenir les autorisations appropriées.'
      },
      {
        q: 'Quelles langues sont prises en charge ?',
        a: 'Notre modèle de clonage de voix par IA prend en charge l\'anglais, le chinois (mandarin), le japonais et le coréen, et est entraîné pour obtenir une prononciation et une intonation naturelles.'
      },
      {
        q: 'Quelles sont les exigences pour les échantillons audio ?',
        a: 'Nous recommandons d\'utiliser un enregistrement de 3 à 10 secondes, clair, avec un seul locuteur, un débit de parole normal et un bruit de fond minimal. Des enregistrements standard sur smartphone suffisent.'
      },
      {
        q: 'Existe-t-il des restrictions d\'utilisation ?',
        a: 'Ne pas utiliser pour l\'usurpation d\'identité, la fraude, les discours de haine ou le spam. Veuillez respecter les droits d\'auteur et obtenir le consentement avant de cloner la voix d\'autrui.'
      },
      {
        q: 'Y aura-t-il une API de clonage de voix par IA à l\'avenir ?',
        a: 'Actuellement, il n\'y a pas d\'API de clonage de voix par IA, mais nous prévoyons de publier prochainement une interface d\'accès programmatique pour notre service de clonage de voix par IA.'
      },
      {
        q: 'Comment contacter l\'assistance ?',
        a: "Pour obtenir de l'aide, veuillez envoyer un e-mail à notre équipe d'assistance à support{'@'}magicvoice.online. Nous visons à répondre dans un délai d'un jour ouvrable."
      }
    ]
  }
}
