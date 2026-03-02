export default {
  common: {
    appName: 'MagicVoice',
    close: 'Fechar',
    subtitle: 'Sistema de atendimento ao cliente inteligente',
    backHome: 'Voltar ao Início',
    delete: 'Excluir',
    cancel: 'Cancelar',
    confirm: 'Confirmar',
    save: 'Salvar',
    warning: 'Aviso',
    tips: 'Dicas',
    loginRequired: 'Por favor, faça login para continuar',
    deleteSuccess: 'Excluído com sucesso',
    deleteFailed: 'Falha ao excluir',
    saveSuccess: 'Salvo com sucesso',
    saveFailed: 'Falha ao salvar',
    index: 'Nº',
    cookieDisabledTitle: 'Cookies desativados',
    cookieDisabledMessage: 'O seu navegador desativou os cookies. Este site precisa de cookies para funcionar corretamente (por exemplo, para login). Por favor, ative os cookies nas configurações do seu navegador e recarregue a página.'
  },
  nav: {
    home: 'Início',
    audioTTS: 'Criação de Áudio',
    myVoiceModels: 'Meus Modelos de Voz',
    modelPlaza: 'Praça de Modelos',
    knowledgeBase: 'Base de Conhecimento',
    customerService: 'Serviço',
    tasks: 'Gerenciamento de Tarefas',
    login: 'Entrar',
    logout: 'Sair',
    logoutSuccess: 'Sair com sucesso',
    language: 'Idioma',
    userProfile: 'Perfil',
    recharge: 'Recarregar'
  },
  home: {
    welcome: 'MagicVoice',
    subtitle: 'Redefinindo as infinitas possibilidades do som',
    promotion: 'Novos usuários, façam login para ganhar 300 créditos, nunca expira!',
    description: 'A MagicVoice dedica-se a explorar os limites da tecnologia de voz. Integramos continuamente os modelos de IA mais avançados do mundo, focando em aplicações de ponta em síntese de voz, clonagem de voz e processamento de áudio. Através de algoritmos de aprendizado profundo e engenharia de voz refinada, fornecemos excelentes soluções de áudio para criadores, desenvolvedores e usuários corporativos, tornando cada som rico em textura e criando uma experiência de áudio de alta qualidade para você. Seja uma personalização de voz individual ou uma produção de áudio de nível profissional, a MagicVoice é sua parceira de voz inteligente de confiança.'
  },
  login: {
    title: 'Entrar',
    email: 'E-mail',
    emailPlaceholder: "voce{'@'}exemplo.com",
    loginBtn: 'Obter link de acesso',
    linkSent: 'Link enviado',
    or: 'ou',
    loginWithGoogle: 'Entrar com Google',
    loginWithGitHub: 'Entrar com GitHub',
    loginSuccess: 'Login com sucesso',
    magicLinkSent: 'Um link de acesso foi enviado para o seu e-mail, clique no link para entrar diretamente',
    fail: 'Falha ao entrar',
    newUserWelcome: 'Bem-vindo! Foram creditados 300 créditos iniciais para você.',
    googleLoginNotImplemented: 'O login com Google não está implementado',
    githubLoginNotImplemented: 'O login com GitHub não está implementado',
    useEmailLogin: 'Entrar com E-mail',
    collapseEmailLogin: 'Recolher login com e e-mail'
  },
  emailVerify: {
    verifying: 'Verificando link de acesso...',
    pleaseWait: 'Por favor, aguarde',
    success: 'Login com sucesso',
    redirecting: 'Redirecionando para a página inicial...',
    failed: 'Falha na verificação',
    invalidOrExpired: 'O link de acesso é inválido ou expirou, por favor solicite um novo',
    backToLogin: 'Voltar para a página de login'
  },
  register: {
    title: 'Registro de Usuário',
    subtitle: 'Criar nova conta',
    username: 'Nome de usuário',
    usernamePlaceholder: 'Digite o nome de usuário',
    email: 'E-mail',
    emailPlaceholder: 'Digite o e-mail',
    password: 'Senha',
    passwordPlaceholder: 'Digite a senha',
    confirmPassword: 'Confirmar Senha',
    confirmPasswordPlaceholder: 'Digite a senha novamente',
    agreement: 'Eu li e concordo com os',
    terms: 'Termos de Serviço',
    privacy: 'Política de Privacidade',
    registerBtn: 'Registrar',
    loginLink: 'Já tem uma conta?',
    loginBtn: 'Entrar agora',
    success: 'Registro com sucesso',
    fail: 'Falha ao registrar',
    passwordMismatch: 'As senhas não coincidem'
  },
  audioTTS: {
    title: 'Criação de Áudio',
    subtitle: 'Clonagem de Voz e Design de Voz',
    download: 'Baixar Áudio',
    downloadSuccess: 'Download com sucesso',
    preview: 'Ouvir',
    noAudioToPreview: 'Nenhum áudio para ouvir',
    playingAudio: 'Reproduzindo áudio',
    audioCleared: 'Áudio limpo',
    language: {
      auto: 'Detecção automática',
      chinese: 'Chinês',
      english: 'Inglês',
      japanese: 'Japonês',
      korean: 'Coreano',
      french: 'Francês',
      german: 'Alemão',
      spanish: 'Espanhol',
      portuguese: 'Português',
      russian: 'Russo'
    },
    tab: {
      voiceCloning: 'Clonagem de Voz',
      voiceDesign: 'Design de Voz',
      voiceConvert: 'Modificador de Voz'
    },
    polling: {
      generating: 'Gerando...'
    },
    voiceCloning: {
      description: 'A tecnologia de clonagem de voz por IA mais rápida e precisa disponível hoje. Experimente a clonagem de voz de alta qualidade com apenas 3 segundos de áudio!',
      refSource: 'Fonte de referência',
      refSourceDesc: 'Carregue ou grave a voz que deseja clonar',
      genTarget: 'Texto de destino',
      genTargetDesc: 'Digite o conteúdo de texto que deseja gerar',
      refAudio: 'Áudio de Referência',
      dragDropOrClick: 'Arraste e solte o arquivo de áudio aqui, ou clique no botão abaixo',
      browseFiles: 'Procurar arquivos',
      record: 'Iniciar gravação',
      stopRecord: 'Parar gravação',
      recording: 'Gravando',
      clear: 'Limpar',
      supportedFormats: 'Formatos suportados: WAV, MP3, OGG, M4A',
      recordedAudio: 'Áudio gravado',
      refText: 'Texto de referência',
      refTextPlaceholder: 'Digite o texto de referência (opcional)',
      language: 'Idioma',
      targetText: 'Texto de destino',
      targetTextPlaceholder: 'Digite o texto para gerar (máx. 1000 caracteres)',
      generate: 'Gerar Voz',
      generateSuccess: 'Geração com sucesso',
      generateFailed: 'Falha na geração',
      invalidFormat: 'Apenas formatos de arquivo de áudio são suportados',
      pleaseSelectAudio: 'Por favor, selecione um áudio de referência ou grave um áudio',
      pleaseEnterTargetText: 'Por favor, digite o texto de destino',
      recordingStarted: 'Gravação iniciada',
      recordingStopped: 'Gravação parada',
      recordingFailed: 'Falha na gravação, verifique as permissões do microfone',
      fileSelected: 'Arquivo selecionado',
      cleared: 'Áudio limpo',
      play: 'Ouvir',
      pause: 'Pausar',
      stop: 'Parar',
      start: 'Início (seg)',
      end: 'Fim (seg)',
      trimmed: 'Cortado',
      resetTrim: 'Redefinir corte',
      applyTrim: 'Aplicar corte',
      trimApplied: 'Corte aplicado',
      trimFailed: 'Falha no corte',
      trimReset: 'Corte redefinido'
    },
    audioComponent: {
      recording: 'Gravando...',
      stopRecording: 'Parar gravação',
      audioReady: 'Amostra de áudio pronta',
      tips: {
        quality: 'Use áudio de alta qualidade sem ruído de fundo',
        duration: 'Duração: {min}-{max}s (ideal {optimal}s)',
        speech: 'Fale naturalmente em um ritmo normal',
        format: 'Suportado: MP3, WAV, M4A, OGG (Máx. 10MB)'
      },
      error: {
        duration: 'Duração do áudio não atendida. Carregue entre {min} e {max} segundos de áudio. Atual: {current}s',
        readFailed: 'Falha ao ler o arquivo de áudio',
        microphoneAccess: 'Não é possível acessar o microfone'
      }
    },
    voiceDesign: {
      description: 'Não é necessário gravar — basta descrever a voz que você imagina e deixar a IA criar uma voz exclusiva e única para você!',
      language: 'Idioma',
      voiceDesc: 'Descrição da Voz',
      genContent: 'Conteúdo da Geração',
      voiceDescription: 'Descrição da Voz',
      voiceDescriptionPlaceholder: 'Descreva as características de voz desejadas, ex: voz feminina jovem, suave, clara, magnética, etc.',
      targetText: 'Texto de destino',
      targetTextPlaceholder: 'Digite o texto para gerar (máx. 1000 caracteres)',
      generate: 'Gerar Voz',
      generateSuccess: 'Geração com sucesso',
      generateFailed: 'Falha na geração',
      pleaseEnterTargetText: 'Por favor, digite o texto de destino',
      pleaseEnterVoiceDescription: 'Por favor, digite a descrição da voz',
      taskSubmitted: 'Tarefa enviada, processando em segundo plano',
      submitFailed: 'Falha ao enviar a tarefa',
      checkTasks: 'Você pode acompanhar o progresso na página de Gerenciamento de Tarefas'
    },
    voiceConvert: {
      description: 'Converter o estilo de voz de um áudio de origem para o timbre de um áudio de referência.',
      sourceAudio: 'Áudio de Origem',
      sourceAudioDesc: 'Carregue o áudio original que você deseja mudar a voz (máx. 30s)',
      targetAudio: 'Áudio de Referência',
      targetAudioDesc: 'Carregue o áudio da voz de destino que você deseja imitar (3~20s)',
      convertStyle: 'Estilo de Conversão',
      convertStyleDesc: 'Se deve preservar a emoção e o estilo do áudio de origem (ative para tentar a conversão de estilo)',
      generate: 'Iniciar Conversão',
      generateSuccess: 'Conversão com Sucesso',
      submitFailed: 'Falha ao Enviar',
      pleaseSelectSourceAudio: 'Por favor, carregue o áudio de origem',
      pleaseSelectTargetAudio: 'Por favor, carregue o áudio de referência',
      creditsCost: 'Custo estimado da conversão: {cost} créditos'
    },
    viewTasks: 'Ver Tarefas'
  },
  taskManager: {
    title: 'Gerenciamento de Tarefas',
    refresh: 'Atualizar',
    all: 'Todas as Tarefas',
    empty: 'Nenhuma tarefa',
    taskId: 'ID da Tarefa',
    speechText: 'Texto de Voz',
    createdAt: 'Criado em',
    startedAt: 'Iniciado em',
    completedAt: 'Concluído em',
    progress: 'Progresso',
    error: 'Erro',
    viewResult: 'Ver Resultado',
    download: 'Baixar',
    retry: 'Repetir',
    copyId: 'Copiar ID',
    taskTypes: {
      voiceClone: 'Clonagem de Voz',
      voiceDesign: 'Design de Voz',
      modelGenerate: 'Geração de Modelo',
      voiceConvert: 'Modificador de Voz'
    },
    status: {
      pending: 'Em execução',
      running: 'Em execução',
      completed: 'Concluído',
      failed: 'Falha'
    },
    viewResultFailed: 'Falha ao ver o resultado',
    downloadSuccess: 'Download com sucesso',
    downloadFailed: 'Falha no download',
    retryNotImplemented: 'A função de repetir ainda não está implementada',
    copySuccess: 'ID copiado com sucesso',
    copyFailed: 'Falha ao copiar ID',
    creditsUsed: '{amount} créditos usados',
    generatedAudio: 'Áudio Gerado'
  },
  knowledgeBase: {
    title: 'Construção da Base de Conhecimento',
    subtitle: 'Carregue documentos e construua uma base de conhecimento corporativa',
    tab: {
      upload: 'Upload de Documentos',
      manage: 'Gerenciamento da BC',
      vectorize: 'Configuração de Vetorização'
    }
  },
  customerService: {
    title: 'Integração de Atendimento ao Cliente',
    subtitle: 'Configurar e gerenciar a integração de atendimento ao cliente inteligente',
    tab: {
      channels: 'Configuração de Canais',
      ai: 'Configuração de IA',
      sessions: 'Gerenciamento de Sessões',
      monitor: 'Monitor em Tempo Real'
    }
  },
  userProfile: {
    title: 'Perfil do Usuário',
    tabs: {
      info: 'Info',
      pointsHistory: 'Histórico de Créditos',
      orders: 'Pedidos',
      orderHistory: 'Histórico de Pedidos'
    },
    userInfo: {
      title: 'Informações Básicas',
      username: 'Nome de usuário',
      email: 'E-mail',
      registerDate: 'Data de registro',
      lastLogin: 'Último login'
    },
    points: {
      title: 'Créditos Atuais',
      unit: 'créditos',
      totalEarned: 'Total ganho',
      totalUsed: 'Total usado',
      estimated: 'Custo estimado',
      insufficient: 'Créditos insuficientes. Necessário: {required}, disponível: {current}',
      activeTaskExists: 'Você tem uma tarefa em andamento. Aguarde até que ela seja concluída antes de enviar uma nova.',
      recharge: 'Recarregar'
    },
    pointsHistory: {
      id: 'ID',
      type: 'Tipo',
      earn: 'Ganho',
      use: 'Uso',
      amount: 'Quantidade',
      balanceAfter: 'Saldo após',
      description: 'Descrição',
      createdAt: 'Hora'
    },
    orders: {
      orderNo: 'Nº do Pedido',
      productName: 'Nome do Produto',
      amount: 'Quantidade',
      status: 'Status',
      createdAt: 'Criado em',
      action: 'Ação',
      viewDetail: 'Ver Detalhes'
    },
    orderHistory: {
      orderNo: 'Nº do Pedido',
      creemOrderId: 'ID do pedido Creem',
      productName: 'Nome do Produto',
      amount: 'Quantidade',
      status: 'Status',
      createdAt: 'Criado em',
      paidAt: 'Pago em',
      completedAt: 'Concluído em',
      action: 'Ação',
      viewDetail: 'Ver Detalhes'
    },
    orderStatus: {
      pending: 'Pendente',
      paid: 'Pago',
      processing: 'Processando',
      completed: 'Concluído',
      cancelled: 'Cancelado',
      refunded: 'Reembolsado',
      failed: 'Falha',
      expired: 'Expirado'
    },
    messages: {
      fetchPointsFailed: 'Falha ao obter informações de créditos',
      fetchHistoryFailed: 'Falha ao obter histórico',
      fetchOrdersFailed: 'Falha ao obter pedidos',
      viewDetailNotImplemented: 'A função de ver detalhes ainda não está implementada'
    }
  },
  modelPlaza: {
    title: 'Praça de Modelos',
    subtitle: 'Explore e use modelos de voz públicos',
    noModels: 'Nenhum modelo público encontrado',
    fetchFailed: 'Falha ao obter a lista de modelos',
    playError: 'Falha ao reproduzir áudio',
    usageCount: 'usos'
  },
  myVoiceModels: {
    title: 'Meus Modelos de Voz',
    subtitle: 'Gerencie seus modelos de voz personalizados',
    all: 'Tudo',
    temporary: 'Temporário',
    custom: 'Personalizado',
    noModels: 'Nenhum modelo de voz encontrado',
    use: 'Usar',
    fetchFailed: 'Falha ao obter modelos de voz',
    noPreview: 'Nenhum áudio de visualização disponível para este modelo',
    playError: 'Falha ao reproduzir áudio',
    deleteConfirm: 'Tem certeza de que deseja excluir este modelo de voz?',
    public: 'Público',
    private: 'Privado',
    viewDescription: 'Ver Descrição',
    voiceDescription: 'Descrição da Voz',
    saveModel: 'Salvar como Modelo',
    modelName: 'Nome do Modelo',
    modelNamePlaceholder: 'Digite o nome do modelo',
    modelDesc: 'Descrição do Modelo',
    modelDescPlaceholder: 'Digite a descrição do modelo (opcional)',
    saveModelCost: 'Salvar este modelo custará aproximadamente {cost} créditos',
    saveSuccess: 'Salvo com sucesso',
    saveFailed: 'Falha ao salvar',
    sourceType: 'Tipo de Origem',
    sourceCLONE: 'Clonagem de Voz',
    sourceDESIGN: 'Design de Voz',
    createModel: 'Criar Modelo',
    generateSpeech: 'Gerar Fala',
    upgradePro: 'Melhorar para Pro',
    limitInfo: 'Limite de 1000 caracteres por geração. Disponível: 1000 caracteres.',
    enterPlaceholder: 'Digite o que você quer dizer com sua voz...',
    editModel: 'Editar Modelo',
    publishTitle: 'Editar Modelo de Voz',
    publishSubtitle: 'Preencha os detalhes para compartilhar seu modelo de voz com outros',
    visibility: 'Visibilidade',
    publicDesc: 'Qualquer pessoa pode encontrar e usar seu modelo de voz',
    unlisted: 'Privado',
    unlistedDesc: 'Apenas você pode usar este modelo',
    onlyCloneCanBePublic: 'Apenas modelos de clonagem de voz podem ser públicos',
    privateDesc: 'Apenas você tem acesso a este modelo de voz',
    coverImage: 'Imagem de Capa',
    coverDesc: 'Recomendamos usar imagens quadradas (proporção 1:1). As imagens serão redimensionadas para 512x512 pixels.',
    addTags: 'Adicionar Etiquetas',
    tagPlaceholder: 'Adicionar etiquetas, pressione Enter para confirmar',
    recommendedTags: 'Etiquetas Recomendadas',
    nextStep: 'Próximo',
    prevStep: 'Anterior',
    cropTitle: 'Recortar Capa',
    cropConfirm: 'Concluir Recorte',
    clickToUpload: 'Clique para carregar',
    usageCount: 'usos',
    voiceGenerator: 'Gerador de Voz',
    originalVoice: 'Voz Original',
    usageCountFormat: '{count} usos',
    tempModel: 'Modelo Temporário',
    unknownUser: 'Usuário Desconhecido',
    enterPlaceholder: 'Digite o que você quer dizer com sua voz...'
  },
  recharge: {
    title: 'Centro de Recarga',
    subtitle: 'Comprar Créditos',
    currentCredits: 'Créditos Atuais',
    selectPlan: 'Selecionar Plano',
    plans: {
      basic: 'Básico',
      standard: 'Padrão',
      premium: 'Premium'
    },
    buy: 'Comprar Agora',
    success: 'Compra com Sucesso',
    failed: 'Falha na Compra',
    mockSuccess: 'Recarga com sucesso (simulação)! Créditos adicionados.',
    paymentDesc: 'Pague ${amount} para obter {credits} créditos',
    mostPopular: 'Mais Popular',
    bestValue: 'Melhor Valor',
    vipTip: 'Recharge any amount to become a permanent VIP and unlock up to 1000 characters for text-to-speech generation.'
  },
  payment: {
    success: {
      title: 'Pagamento com Sucesso',
      description: 'Seu pagamento foi concluído. Os créditos serão adicionados à sua conta em alguns minutos.',
      checking: 'Verificando resultado do pagamento...',
      backToDashboard: 'Voltar ao Painel'
    }
  },
  userLevel: {
    normal: 'Normal User',
    vip: 'VIP User'
  },
  footer: {
    slogan: 'A voz de IA mais humana',
    recharge: 'Recarregar',
    privacy: 'Privacidade',
    terms: 'Termos',
    refund: 'Reembolso',
    contact: 'Contato',
    contactDialog: {
      title: 'Contate-nos',
      content: "Se você tiver alguma dúvida sobre a tarefa, contate-nos: support{'@'}magicvoice.online"
    }
  },
  faq: {
    title: 'Perguntas Frequentes',
    subtitle: 'Reunimos respostas para as perguntas mais comuns sobre a tecnologia de clonagem de voz por IA',
    questions: [
      {
        q: 'Como começo a usar a clonagem de voz por IA?',
        a: "Visite nossa página de clonagem de voz por IA (https://magicvoice.online) e carregue um arquivo de áudio ou grave uma amostra de 3 segundos diretamente no seu navegador. Em segundos, nossa IA gerará seu clone de voz personalizado."
      },
      {
        q: 'Posso usar as vozes geradas para fins comerciais?',
        a: 'Apenas os usuários pagos podem usar as vozes geradas para projetos comerciais. Os usuários gratuitos estão limitados ao uso pessoal não comercial. Ao clonar vozes de outras pessoas, cumpra as leis pertinentes e obtenha a permissão adequada.'
      },
      {
        q: 'Quais idiomas são suportados?',
        a: 'Nosso modelo de clonagem de voz por IA suporta inglês, chinês (mandarim), japonês e coreano, e é treinado para alcançar uma pronúncia e entonação naturais.'
      },
      {
        q: 'Quais são os requisitos para amostras de áudio?',
        a: 'Recomendamos o uso de uma gravação de 3 a 10 segundos que seja clara, com um único falante, velocidade de fala normal e ruído de fundo mínimo. Gravações padrão de smartphones são suficientes.'
      },
      {
        q: 'Existem restrições de uso?',
        a: 'Não use para falsificação de identidade, fraude, discurso de ódio ou spam. Respeite os direitos autorais e obtenha o consentimento antes de clonar as vozes de terceiros.'
      },
      {
        q: 'Haverá uma API de Clonagem de Voz por IA no futuro?',
        a: 'Atualmente, não há uma API de clonagem de voz por IA, mas planejamos lançar em breve uma interface de acesso programático para nosso serviço de clonagem de voz por IA.'
      },
      {
        q: 'Como entro em contato com o suporte?',
        a: "Para obter ajuda, envie um e-mail para nossa equipe de suporte em support{'@'}magicvoice.online. Nosso objetivo é responder em até um dia útil."
      }
    ]
  },
  privacyPolicy: {
    title: 'Política de Privacidade',
    updateDate: 'Última atualização: 20 de fevereiro de 2026',
    intro: 'Welcome to <strong>MagicVoice.online</strong> (hereinafter referred to as "Company", "we", "us" or "our")! We operate the website <a href="https://magicvoice.online">https://magicvoice.online</a> (hereinafter referred to as "Website" or "Site"). This page aims to explain our policies regarding the collection, use, and disclosure of personal data when you use our Website, as well as the rights you have regarding this data.',
    sections: {
      collection: {
        title: '1. Coleta de Informações',
        content: 'Coletamos vários tipos de informações de e sobre os usuários do nosso site, incluindo:',
        list: [
          '<strong>Informações Pessoais:</strong> Durante o uso do nosso site, podemos solicitar que você nos forneça certas informações de identificação pessoal que podem ser usadas para contatá-lo ou identificá-lo. Isso pode incluir, mas não se limita a: seu endereço de e-mail, nome, número de telefone e endereço para correspondência.',
          '<strong>Dados de Uso:</strong> Também podemos coletar informações sobre como o site é acessado e usado. Isso inclui o endereço IP, tipo de navegador, versão do navegador, páginas visitadas, hora e data da visita, tempo gasto nas páginas, identificadores exclusivos de dispositivos e outros dados de diagnóstico.',
          '<strong>Cookies e Tecnologias de Rastreamento:</strong> Usamos cookies, web beacons e tecnologias de rastreamento relacionadas para entender sua atividade em nosso site. Isso nos ajuda a otimizar a experiência do usuário e melhorar continuamente nossos serviços.'
        ]
      },
      usage: {
        title: '2. Uso das Informações',
        content: 'As informações que coletamos serão usadas para os seguintes fins:',
        list: [
          'Para fornecer, manter e melhorar nosso site e serviços;',
          'Para responder às suas solicitações e fornecer suporte ao cliente;',
          'Para enviar notificações sobre produtos, serviços, ofertas, promoções e eventos;',
          'Para monitorar e analisar tendências, uso e atividades relacionadas ao nosso site;',
          'Para detectar, investigar e prevenir transações fraudulentas e outras atividades ilegais;',
          'Para cumprir as obrigações legais e fazer cumprir nossos Termos de Serviço;',
          'Para cumprir outros fins específicos informados ao coletar as informações.'
        ]
      },
      disclosure: {
        title: '3. Divulgação de Informações',
        content: 'Podemos compartilhar suas informações nas seguintes circunstâncias:',
        list: [
          '<strong>Prestadores de Serviços Terceirizados:</strong> Compartilhado com fornecedores que prestam serviços em nosso nome (por exemplo, processadores de pagamento, provedores de hospedagem em nuvem, provedores de serviços de e-mail).',
          '<strong>Parceiros:</strong> Compartilhado com nossas afiliadas, parceiros e outros terceiros para fins de marketing e publicidade.',
          '<strong>Requisitos Legais:</strong> Se acreditarmos que a divulgação de informações é necessária para cumprir as leis aplicáveis, regulamentos, processos legais ou solicitações governamentais, ou para investigar e prevenir possíveis atividades ilegais, fraude ou problemas de segurança.'
        ]
      },
      security: {
        title: '4. Segurança dos Dados',
        content: 'Embora tomemos medidas comerciais razoáveis para garantir a segurança de suas informações, observe que nenhum método de transmissão pela Internet ou método de armazenamento eletrônico é 100% seguro. No podemos garantir a segurança absoluta de suas informações.'
      },
      thirdParty: {
        title: '5. Links para Sites de Terceiros',
        content: 'Este site pode conter links para sites de terceiros que não são operados por nós. Se você clicar em tal link, será direcionado ao site desse terceiro. Recomendamos fortemente que você revise a Política de Privacidade de cada site que visitar. Não assumimos qualquer responsabilidade pelo conteúdo, políticas de privacidade ou práticas de sites ou serviços de terceiros.'
      },
      children: {
        title: '6. Privacidade das Crianças',
        content: 'Nosso site não se destina a indivíduos <strong>menores de 13 anos</strong>. Não coletamos intencionalmente informações pessoais de crianças menores de 13 anos. Se você é pai ou responsável e sabe que seu filho nos forneceu informações pessoais, entre em contato conosco imediatamente para que possamos tomar as medidas necessárias para remover tais informações.'
      },
      changes: {
        title: '7. Alterações na Política de Privacidade',
        content: 'Podemos atualizar esta Política de Privacidade de tempos em tempos. Quaisquer alterações serão publicadas diretamente nesta página. Recomendamos que você revise esta Política de Privacidade periodicamente para se manter informado sobre como estamos protegendo suas informações pessoais.'
      },
      contact: {
        title: '8. Contato',
        content: 'Se você tiver alguma dúvida, preocupação ou feedback sobre esta Política de Privacidade, entre em contato conosco através de:',
        emailLabel: 'E-mail'
      }
    }
  }
}
